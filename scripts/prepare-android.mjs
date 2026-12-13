import fs from 'node:fs';
import path from 'node:path';
const target = 'android/app/src/main/java/se/handla/prototype';
fs.mkdirSync(target, {recursive:true});
for (const name of ['MainActivity.java','PrimatNativePlugin.java','BackupNativePlugin.java']) {
  fs.copyFileSync(path.join('native/android',name),path.join(target,name));
}
const manifest='android/app/src/main/AndroidManifest.xml';
let xml=fs.readFileSync(manifest,'utf8');
if (!xml.includes('android:allowBackup="true"')) throw new Error('Unexpected Android manifest template');
xml=xml.replace('android:allowBackup="true"','android:allowBackup="false"');
if (!xml.includes('android:icon="@mipmap/ic_launcher"')) throw new Error('Unexpected launcher icon template');
xml=xml.replace('android:icon="@mipmap/ic_launcher"','android:icon="@mipmap/ic_smahandla"')
       .replace('android:roundIcon="@mipmap/ic_launcher_round"','android:roundIcon="@mipmap/ic_smahandla"');
const res='android/app/src/main/res';
const artwork=Buffer.from(fs.readFileSync('native/android/launcher-icon.webp.base64','utf8').trim(),'base64');
if(artwork.toString('ascii',0,4)!=='RIFF'||artwork.toString('ascii',8,12)!=='WEBP')throw new Error('Invalid launcher image');
for(const folder of ['mipmap-nodpi','mipmap-anydpi-v26','drawable-nodpi','drawable','values']){
  fs.mkdirSync(path.join(res,folder),{recursive:true});
}
fs.writeFileSync(path.join(res,'mipmap-nodpi/ic_smahandla.webp'),artwork);
fs.writeFileSync(path.join(res,'drawable-nodpi/smahandla_launcher_art.webp'),artwork);
fs.writeFileSync(path.join(res,'drawable/smahandla_launcher_foreground.xml'),`<?xml version="1.0" encoding="utf-8"?>
<inset xmlns:android="http://schemas.android.com/apk/res/android"
    android:drawable="@drawable/smahandla_launcher_art" android:inset="17%" />
`);
fs.writeFileSync(path.join(res,'values/smahandla_launcher_colors.xml'),`<?xml version="1.0" encoding="utf-8"?>
<resources><color name="smahandla_launcher_background">#167F59</color></resources>
`);
fs.writeFileSync(path.join(res,'mipmap-anydpi-v26/ic_smahandla.xml'),`<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/smahandla_launcher_background" />
    <foreground android:drawable="@drawable/smahandla_launcher_foreground" />
</adaptive-icon>
`);

fs.writeFileSync(manifest,xml);
const gradle='android/app/build.gradle';
let g=fs.readFileSync(gradle,'utf8');
const code=Number(process.env.GITHUB_RUN_NUMBER||1);
if (!Number.isSafeInteger(code)||code<1) throw new Error('Invalid versionCode');
if (!/versionCode\s+1\b/.test(g)||!/versionName\s+"1\.0"/.test(g)) throw new Error('Unexpected Android Gradle template');
const version=JSON.parse(fs.readFileSync('package.json','utf8')).version;
if(!/^\d+\.\d+\.\d+$/.test(version))throw new Error('Invalid package version');
g=g.replace(/versionCode\s+1\b/,'versionCode '+code).replace(/versionName\s+"1\.0"/,'versionName "'+version+'"');
fs.writeFileSync(gradle,g);
