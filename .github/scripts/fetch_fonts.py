"""ينزّل خطَّي التطبيق المكتوبين في fonts.txt من مستودع Google Fonts.

ينتج في app/src/main/res/font:
  title_regular.ttf, title_bold.ttf, body_regular.ttf, body_bold.ttf
لا يُفشل البناء أبداً: إن تعذّر شيء يكتب تنبيهاً ويستعمل التطبيق خط الهاتف.
"""
import json, os, re, shutil, sys, urllib.request

OUT = "app/src/main/res/font"
API = "https://api.github.com/repos/google/fonts/contents/{lic}/{dir}"
TOKEN = os.environ.get("GITHUB_TOKEN", "")


def get(url):
    req = urllib.request.Request(url, headers={"User-Agent": "cheikhiyya-build"})
    if TOKEN and "api.github.com" in url:
        req.add_header("Authorization", "Bearer " + TOKEN)
    with urllib.request.urlopen(req, timeout=60) as r:
        return r.read()


def read_config():
    cfg = {}
    for line in open("fonts.txt", encoding="utf-8"):
        line = line.strip()
        if not line or line.startswith("#") or "=" not in line:
            continue
        k, v = line.split("=", 1)
        cfg[k.strip().upper()] = v.strip()
    return cfg


def pick(files, want_bold):
    ttf = [f for f in files if f["name"].lower().endswith(".ttf")]
    upright = [f for f in ttf if "italic" not in f["name"].lower()]
    variable = [f for f in upright if "[" in f["name"]]
    if variable:
        return variable[0]
    names = ["-Bold.ttf", "-SemiBold.ttf", "-Medium.ttf"] if want_bold else ["-Regular.ttf", "-Medium.ttf", "-Book.ttf"]
    for n in names:
        for f in upright:
            if f["name"].endswith(n):
                return f
    return upright[0] if upright and not want_bold else None


def fetch(role, family):
    folder = re.sub(r"[^a-z0-9]", "", family.lower())
    files = None
    for lic in ("ofl", "apache", "ufl"):
        try:
            files = json.loads(get(API.format(lic=lic, dir=folder)))
            break
        except Exception:
            continue
    if not files:
        print(f"::warning::لم أجد الخط '{family}' في Google Fonts ({role})")
        return
    reg = pick(files, False)
    bold = pick(files, True)
    if not reg:
        print(f"::warning::لا يوجد ملف TTF للخط '{family}'")
        return
    reg_path = f"{OUT}/{role}_regular.ttf"
    open(reg_path, "wb").write(get(reg["download_url"]))
    if bold and bold["name"] != reg["name"]:
        open(f"{OUT}/{role}_bold.ttf", "wb").write(get(bold["download_url"]))
    else:
        shutil.copy(reg_path, f"{OUT}/{role}_bold.ttf")
    print(f"{role}: {family} -> {reg['name']} / {(bold or reg)['name']}")


os.makedirs(OUT, exist_ok=True)
cfg = read_config()
for role, key in (("title", "TITLE"), ("body", "BODY")):
    name = cfg.get(key, "")
    if name:
        try:
            fetch(role, name)
        except Exception as e:
            print(f"::warning::تعذّر تنزيل الخط '{name}': {e}")
sys.exit(0)
