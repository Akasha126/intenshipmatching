// ╔══════════════════════════════════════════════════════════════╗
// ║          FIREBASE CONFIGURATION – InternMatch                ║
// ║                                                              ║
// ║  HOW TO FIND YOUR apiKey & appId:                           ║
// ║  1. Go to https://console.firebase.google.com               ║
// ║  2. Select project: internship-f6876                        ║
// ║  3. Click ⚙️ (Settings) → Project Settings → General tab   ║
// ║  4. Scroll down to "Your apps" → click the web app (</>)    ║
// ║  5. Copy the firebaseConfig values and paste below          ║
// ╚══════════════════════════════════════════════════════════════╝

const firebaseConfig = {
    apiKey: "AIzaSyD6Uht7MHEpwIkqunCKCHtXt-Y0kt_PRYA",        // ← paste from Firebase console
    authDomain: "internship-f6876.firebaseapp.com",
    projectId: "internship-f6876",
    storageBucket: "internship-f6876.appspot.com",
    messagingSenderId: "857585116482",        // ← paste from Firebase console
    appId: "1:857585116482:web:e6f30850d2e64176ee14db",          // ← paste from Firebase console
};

// Initialize Firebase
import { initializeApp } from "https://www.gstatic.com/firebasejs/10.12.0/firebase-app.js";
import {
    getAuth,
    signInWithEmailAndPassword,
    createUserWithEmailAndPassword,
    signInWithPopup,
    GoogleAuthProvider,
    signOut,
    onAuthStateChanged
} from "https://www.gstatic.com/firebasejs/10.12.0/firebase-auth.js";

const app = initializeApp(firebaseConfig);
const auth = getAuth(app);
const provider = new GoogleAuthProvider();

export { auth, provider, signInWithEmailAndPassword, createUserWithEmailAndPassword, signInWithPopup, signOut, onAuthStateChanged };
