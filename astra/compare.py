import sys,subprocess,time,re,json,pathlib
tv=sys.argv[1]
def sh(cmd):
 return subprocess.check_output(['adb','-s',tv,'shell',cmd],timeout=240).decode().strip()
assert sh('getprop ro.product.device')=='r34ay'
stock='cn.cultraview.launcher.technical.open/com.zeasn.launcher.ui.MainActivity'
astra='local.astra/.Home'
def snap(pkg):
 assert pkg in sh('dumpsys window windows | grep mCurrentFocus')
 g=sh('dumpsys gfxinfo '+pkg)
 return [int(re.search(k+r': (\d+)',g)[1]) for k in ['Total frames rendered','Janky frames']]
for target in ([astra] if "astra" in sys.argv else [stock,astra]):
 pkg=target.split('/')[0]
 print(sh('am start -W -n '+target),flush=True)
 time.sleep(5)
 for i in range(3):
  a=snap(pkg)
  sh('for i in 1 2 3; do input keyevent 22; sleep 0.5; input keyevent 21; sleep 0.5; done')
  time.sleep(1)
  b=snap(pkg)
  diff=[y-x for x,y in zip(a,b)]
  print(pkg,i,diff,flush=True)
  assert diff[0]>0 and 0<=diff[1]<=diff[0]
 print(sh('dumpsys meminfo '+pkg+' | grep TOTAL'),flush=True)

