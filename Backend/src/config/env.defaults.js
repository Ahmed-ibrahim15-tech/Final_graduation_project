// Committed runtime config for this graduation project.
//
// Vercel (and most serverless hosts) do NOT load a committed `.env` file into the
// deployed function — only dashboard-defined env vars are injected. Reading the file
// at runtime with dotenv is also unreliable because the file isn't bundled into the
// Lambda. So we ship the config as a plain JS module that is bundled with the code.
//
// Secrets-in-repo is an intentional, accepted choice here (private repo, no sensitive
// production data). Values are applied ONLY when the platform hasn't already provided
// the variable, so host-injected vars (e.g. Vercel's PORT) always take precedence.
const defaults = {
  PORT: "3000",
  MODE: "prod",
  DB_URL:
    "mongodb+srv://mohamedwaleed2308_db_user:159357MEMOmemo@cluster0.hgyyqgf.mongodb.net/FinanceTracker",
  SALT: "12",
  USER: "memowalied323@gmail.com",
  PASS: "cfiddiegvejkjvrg",
  ACCESS_SIGNATURE: "aXJ7Qz4Kp2Lm9Vc6Rn1Wd8Yf3Tg5Bh0Js7Up4Ex2Qa9Zk6",
  ADMIN_ACCESS_SIGNATURE: "Pm3Ng8Hd1Cw5Vt7Lz0Xb4Qr6Ys2Fk9Ju3Ea1Tn8Md5Rp7Bw",
  REFRESH_SIGNATURE: "Zt6Wq2Yn9Hb4Rf1Kx8Pd3Lc7Vg0Js5Ua2Mo4Ne9Td6Bk1Cr",
  ADMIN_REFRESH_SIGNATURE: "Lk9Vd2Tp5Hm8Qb1Wf6Yn3Rc7Xs0Jg4Ua8Ze1Nd5Po2Bw7Mr",
  ACCESS_EXPIRESIN: "3600",
  REFRESH_EXPIRESIN: "604800",
  GOOGLE_CLIENT_ID:
    "517566858379-d92qrpnhkec7jb5dh5c6q6cmmviglm4s.apps.googleusercontent.com",
};

for (const [key, value] of Object.entries(defaults)) {
  if (process.env[key] === undefined || process.env[key] === "") {
    process.env[key] = value;
  }
}

export default defaults;
