"""ينزّل كل الخطوط المكتوبة في fonts.txt من مستودع Google Fonts.

لكل خط يُنتج في app/src/main/res/font:
  f_<slug>_regular.ttf و f_<slug>_bold.ttf
ويكتب قائمة الخطوط الناجحة في app/src/main/assets/font_list.txt بالشكل:
  T|slug|Name   (خط عناوين)      B|slug|Name   (خط نصوص)
الخط الأول في كل قائمة هو الافتراضي. لا يُفشل البناء أبداً.
"""
import json, os, re, shutil, sys, urllib.request

OUT = "app/src/main/res/font"
ASSETS = "app/src/main/assets"
API = "https://api.github.com/repos/google/fonts/contents/{lic}/{dir}"
TOKEN = os.environ.get("GITHUB_TOKEN", "")


def get(url):
    req = urllib.request.Request(url, headers={"User-Agent": "cheikhiyya-build"})
    if TOKEN and "api.github.com" in url:
        req.add_header("Authorization", "Bearer " + TOKEN)
    with urllib.request.urlopen(req, timeout=90) as r:
        return r.read()


def read_config():
    cfg = {}
    for line in open("fonts.txt", encoding="utf-8"):
        line = line.strip()
        if not line or line.startswith("#") or "=" not in line:
            continue
        k, v = line.split("=", 1)
        cfg[k.strip().upper()] = [x.strip() for x in v.split(",") if x.strip()]
    # الصيغة القديمة: TITLE=... و BODY=...
    title = cfg.get("TITLE_FONTS") or cfg.get("TITLE") or []
    body = cfg.get("BODY_FONTS") or cfg.get("BODY") or []
    return title, body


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


def slug_of(family):
    return re.sub(r"[^a-z0-9]", "", family.lower())


def fetch(family):
    folder = slug_of(family)
    files = None
    for lic in ("ofl", "apache", "ufl"):
        try:
            files = json.loads(get(API.format(lic=lic, dir=folder)))
            break
        except Exception:
            continue
    if not files:
        print(f"::warning::لم أجد الخط '{family}' في Google Fonts")
        return False
    reg = pick(files, False)
    bold = pick(files, True)
    if not reg:
        print(f"::warning::لا يوجد ملف TTF للخط '{family}'")
        return False
    reg_path = f"{OUT}/f_{folder}_regular.ttf"
    open(reg_path, "wb").write(get(reg["download_url"]))
    if bold and bold["name"] != reg["name"]:
        open(f"{OUT}/f_{folder}_bold.ttf", "wb").write(get(bold["download_url"]))
    else:
        shutil.copy(reg_path, f"{OUT}/f_{folder}_bold.ttf")
    print(f"OK {family} -> {reg['name']} / {(bold or reg)['name']}")
    return True


os.makedirs(OUT, exist_ok=True)
os.makedirs(ASSETS, exist_ok=True)
title, body = read_config()
ok = {}
for fam in dict.fromkeys(title + body):
    try:
        ok[fam] = fetch(fam)
    except Exception as e:
        print(f"::warning::تعذّر تنزيل الخط '{fam}': {e}")
        ok[fam] = False

lines = [f"T|{slug_of(f)}|{f}" for f in title if ok.get(f)]
lines += [f"B|{slug_of(f)}|{f}" for f in body if ok.get(f)]
open(f"{ASSETS}/font_list.txt", "w", encoding="utf-8").write("\n".join(lines) + "\n")
print(f"{len(lines)} خطاً في القائمة")
sys.exit(0)
