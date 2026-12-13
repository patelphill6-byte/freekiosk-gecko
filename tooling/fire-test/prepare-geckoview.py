import io, json, zipfile, re, sys, pathlib, xml.etree.ElementTree as ET
m=pathlib.Path(sys.argv[1])
aar=next(m.glob('*.aar'))
r=ET.parse(next(m.glob('*.pom'))).getroot()
deps=[]
for dep in r.findall('./{*}dependencies/{*}dependency'):
 g,a,v=(dep.findtext('{*}'+f) for f in ('groupId','artifactId','version'))
 if g!='com.google.android.gms':deps.append(':'.join((g,a,v)))
pathlib.Path('mozilla-runtime.json').write_text(json.dumps(deps))
with zipfile.ZipFile(aar) as z, zipfile.ZipFile('geckoview-local-audit.aar','w') as new:
 for i in z.infolist():
  b=z.read(i)
  if i.filename=='classes.jar':
   raw=io.BytesIO()
   with zipfile.ZipFile(io.BytesIO(b)) as cls, zipfile.ZipFile(raw,'w',zipfile.ZIP_DEFLATED) as out:
    for n in cls.namelist():
     if re.search(r'(WebAuthnUtils|WebAuthnTokenManager)(?:\$[^/]+)?\.class$',n): continue
     p=cls.read(n)
     assert b'com/google/android/gms' not in p,n
     out.writestr(n,p)
    for p in pathlib.Path('classes').rglob('*.class'):out.write(p,p.relative_to('classes').as_posix())
   b=raw.getvalue()
  new.writestr(i,b)
