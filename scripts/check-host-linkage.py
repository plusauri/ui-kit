#!/usr/bin/env python3
"""scripts/check-host-linkage.py <kit-jvm-jar> — do the published host jars still link against this kit?

A host's jar calls the kit by JVM name and descriptor, fixed when the host was compiled. A change that
compiles cleanly for every host from source can still break the jar a host already shipped: dropping an
unused parameter renames a Compose function on the JVM, and the host then throws NoSuchMethodError at
runtime (0.10.0 did this to CopyIconButton). Compiling the hosts cannot see it, so the
release checks the jars.

It downloads the latest JVM jars of each host below from Maven Central, lists every kit class, method and
field they reference (javap), and looks each one up in the given kit jar, walking up superclasses inside
the kit. It exits 1 if any reference no longer links. Run by `./gradlew checkHostLinkage`, which
scripts/release.sh runs with the tests, before anything is committed or tagged.
"""
import os
import re
import subprocess
import sys
import tempfile
import urllib.request
import zipfile

KIT = "plusauri/ui/"
CENTRAL = "https://repo1.maven.org/maven2/com/plusauri"
# Every published host artifact with JVM code; a host that does not use the kit simply adds no references.
HOSTS = ["loquilis-model-jvm", "loquilis-agents-jvm", "loquilis-store-jvm", "loquilis-views-jvm"]
REF = re.compile(r"// (Method|InterfaceMethod|Field) (" + re.escape(KIT) + r"[^.\s]+)\.(\"[^\"]+\"|[^:\s]+):(\S+)")


def latest(artifact):
    meta = urllib.request.urlopen(f"{CENTRAL}/{artifact}/maven-metadata.xml", timeout=30).read().decode()
    return re.search(r"<release>([^<]+)</release>", meta).group(1)


def javap(classes_dir, names, code=True):
    """javap -s -p (and -c for the bytecode) over the given classes, one process for the lot."""
    if not names:
        return ""
    return subprocess.run(["javap", *(["-c"] if code else []), "-s", "-p", "-cp", classes_dir, *names],
                          capture_output=True, text=True).stdout


def members(kit_dir, cls, cache):
    """(superclass, {(name, descriptor)}) for a kit class, or None when the kit has no such class."""
    if cls in cache:
        return cache[cls]
    if not os.path.exists(os.path.join(kit_dir, cls + ".class")):
        cache[cls] = None
        return None
    out = javap(kit_dir, [cls.replace("/", ".")], code=False).splitlines()
    sup = None
    head = next((l for l in out if re.search(r"\b(class|interface)\b", l)), "")
    m = re.search(r"\bextends ([\w.$]+)", head)
    if m and " interface " not in head:
        sup = m.group(1).replace(".", "/")
    found = set()
    for i, line in enumerate(out[:-1]):
        d = out[i + 1].strip()
        if not d.startswith("descriptor: "):
            continue
        d = d[len("descriptor: "):]
        decl = line.split("(")[0].split("=")[0].strip().rstrip(";")
        name = decl.split()[-1] if decl.split() else ""
        name = name.split(".")[-1]
        # A constructor is printed under its class's name; the reference calls it <init>.
        found.add(("<init>" if "(" in line and name == cls.split("/")[-1] else name, d))
    cache[cls] = (sup, found)
    return cache[cls]


def links(kit_dir, cls, name, desc, cache):
    while cls and cls.startswith(KIT):
        got = members(kit_dir, cls, cache)
        if got is None:
            return False
        sup, found = got
        if (name, desc) in found:
            return True
        cls = sup
    # Walked out of the kit (an inherited Object or Compose member): not the kit's to break.
    return cls is not None


def main():
    if len(sys.argv) != 2:
        sys.exit("usage: scripts/check-host-linkage.py <kit-jvm-jar>")
    with tempfile.TemporaryDirectory() as tmp:
        kit_dir = os.path.join(tmp, "kit")
        zipfile.ZipFile(sys.argv[1]).extractall(kit_dir)
        refs = set()
        for artifact in HOSTS:
            version = latest(artifact)
            jar = os.path.join(tmp, f"{artifact}-{version}.jar")
            urllib.request.urlretrieve(f"{CENTRAL}/{artifact}/{version}/{artifact}-{version}.jar", jar)
            host_dir = os.path.join(tmp, artifact)
            zipfile.ZipFile(jar).extractall(host_dir)
            classes = []
            for root, _, files in os.walk(host_dir):
                for f in files:
                    if f.endswith(".class"):
                        classes.append(os.path.relpath(os.path.join(root, f), host_dir)[:-6].replace(os.sep, "."))
            text = "".join(javap(host_dir, classes[i:i + 200]) for i in range(0, len(classes), 200))
            for kind, cls, name, desc in REF.findall(text):
                refs.add((f"{artifact} {version}", kind, cls, name.strip('"'), desc))
        cache = {}
        broken = sorted(r for r in refs if not links(kit_dir, r[2], r[3], r[4], cache))
        distinct = {r[1:] for r in refs}
        hosts = sorted({r[0] for r in refs})
        print(f"host linkage: {len(distinct) - len({b[1:] for b in broken})} of {len(distinct)} kit references link"
              f" ({', '.join(hosts) or 'no host references the kit'})")
        for host, kind, cls, name, desc in broken:
            print(f"  ✗ {host}: {kind} {cls}.{name}{desc}")
        sys.exit(1 if broken else 0)


if __name__ == "__main__":
    main()
