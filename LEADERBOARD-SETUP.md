# Leaderboard setup (free, about 10 minutes)

The leaderboard is the only part of Binu Tracker that needs internet. It uses a free Firebase Firestore database.

1. Go to https://console.firebase.google.com and sign in with a Google account.
2. **Add project** -> name it `binu-tracker` -> you can turn Google Analytics off -> Create.
3. Left menu -> **Build -> Firestore Database -> Create database** -> pick any location -> **Start in production mode**.
4. (Also do this again if the leaderboard stops updating or photos do not show.) Open the **Rules** tab, delete everything, paste this, then press **Publish**:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /weeks/{week}/users/{user} {
      allow read: if true;
      allow create, update: if request.resource.data.keys().hasOnly(['name','min','pts','t','g','s','b','pic'])
        && request.resource.data.min is int && request.resource.data.pts is int
        && request.resource.data.g is int && request.resource.data.s is int && request.resource.data.b is int
        && request.resource.data.pic.size() < 30000
        && request.resource.data.pts <= 20000;
      allow delete: if false;
    }
  }
}
```

5. Click the gear icon -> **Project settings -> General**. Copy the **Project ID**.
6. Scroll to "Your apps" -> click the web icon **</>** -> register the app (any name) -> copy the `apiKey` value.
7. Open `config.js` (in the repo's main folder) and fill in the two values:
   `var LB_CFG = { pid: 'your-project-id', key: 'your-apiKey' };`
   You only do this once. New app versions never overwrite `config.js`.
8. Commit. GitHub builds a new APK. Everyone who should be on the same leaderboard must install this same build.

How it works
- Each user's weekly points upload when they open the app or finish a session while online.
- Points = 1 per minute studied + 10 for every day with 30+ minutes.
- A week (Monday to Sunday) becomes final at Sunday midnight (Monday 00:00). After that the app awards the top 3 a gold, silver or bronze medal the next time it is opened online. Medal counts show on the home page and are saved in your backup.
- Open the app online at least once before Sunday midnight so your last scores are uploaded.

Limits: scores come from each phone, so a determined user could fake numbers. This is fine for a group of friends or classmates, not for a public contest.

## Updating from the first version
If you already published the old rules, open Firestore -> Rules, replace them with the block above and press Publish. The new version also uploads medal totals and a small profile picture.
