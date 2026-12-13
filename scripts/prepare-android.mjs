import fs from 'node:fs';
import path from 'node:path';
const target = 'android/app/src/main/java/se/handla/prototype';
fs.mkdirSync(target, {recursive:true});
for (const name of ['MainActivity.java','PrimatNativePlugin.java']) {
  fs.copyFileSync(path.join('native/android',name),path.join(target,name));
}
const manifest='android/app/src/main/AndroidManifest.xml';
let xml=fs.readFileSync(manifest,'utf8');
if (!xml.includes('android:allowBackup="true"')) throw new Error('Unexpected Android manifest template');
xml=xml.replace('android:allowBackup="true"','android:allowBackup="false"');
fs.writeFileSync(manifest,xml);
const gradle='android/app/build.gradle';
let g=fs.readFileSync(gradle,'utf8');
const code=Number(process.env.GITHUB_RUN_NUMBER||1);
if (!Number.isSafeInteger(code)||code<1) throw new Error('Invalid versionCode');
if (!/versionCode\s+1\b/.test(g)||!/versionName\s+"1\.0"/.test(g)) throw new Error('Unexpected Android Gradle template');
g=g.replace(/versionCode\s+1\b/,'versionCode '+code).replace(/versionName\s+"1\.0"/,'versionName "0.6.0"');
fs.writeFileSync(gradle,g);
