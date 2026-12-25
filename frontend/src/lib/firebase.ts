import { getApp, getApps, initializeApp } from "firebase/app";
import {
  getAuth,
  GoogleAuthProvider,
  signInWithPopup,
  signOut,
} from "firebase/auth";

const requiredConfig = {
  apiKey: import.meta.env.VITE_FIREBASE_API_KEY,
  authDomain: import.meta.env.VITE_FIREBASE_AUTH_DOMAIN,
  projectId: import.meta.env.VITE_FIREBASE_PROJECT_ID,
  storageBucket: import.meta.env.VITE_FIREBASE_STORAGE_BUCKET,
  messagingSenderId: import.meta.env.VITE_FIREBASE_MESSAGING_SENDER_ID,
  appId: import.meta.env.VITE_FIREBASE_APP_ID,
  measurementId: import.meta.env.VITE_FIREBASE_MEASUREMENT_ID
};

const configIsPresent = Object.values(requiredConfig).every(Boolean);
const firebaseApp = configIsPresent
  ? getApps().length > 0
    ? getApp()
    : initializeApp(requiredConfig)
  : null;

export const firebaseAuth = firebaseApp ? getAuth(firebaseApp) : null;

const googleProvider = new GoogleAuthProvider();
googleProvider.setCustomParameters({ prompt: "select_account" });

export const signInWithGoogle = async () => {
  if (!firebaseAuth) {
    throw new Error("Google sign-in is not configured. Add the Firebase values to frontend/.env.local.");
  }
  return signInWithPopup(firebaseAuth, googleProvider);
};

export const signOutFromFirebase = async () => {
  if (firebaseAuth) await signOut(firebaseAuth);
};
