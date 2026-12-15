p = 'android/app/src/main/AndroidManifest.xml'
s = open(p, encoding='utf8').read()
q = '<queries><intent><action android:name="android.intent.action.MAIN"/><category android:name="android.intent.category.LAUNCHER"/></intent></queries>\n    '
sv = '''<service android:name=".BlockerService" android:label="Binu Focus Block" android:exported="true"
            android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE">
            <intent-filter><action android:name="android.accessibilityservice.AccessibilityService"/></intent-filter>
            <meta-data android:name="android.accessibilityservice" android:resource="@xml/accessibility_service_config"/>
        </service>
    </application>'''
assert '<application' in s and '</application>' in s
s = s.replace('<application', q + '<application', 1).replace('</application>', sv, 1)
open(p, 'w', encoding='utf8').write(s)
print('manifest patched')
