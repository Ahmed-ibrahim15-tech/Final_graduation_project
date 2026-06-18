import mongoose from "mongoose";

// Cache the connection promise across (serverless) invocations: on Vercel the same
// warm Lambda handles many requests, so we must reuse one pool instead of dialing a
// new connection each time. We also must NOT process.exit() on failure (that would
// kill the function) — instead we clear the cache so the next request retries.
let connectionPromise = null;

const DBconnection = () => {
    if (connectionPromise) return connectionPromise;

    connectionPromise = mongoose
        .connect(process.env.DB_URL)
        .then((conn) => {
            console.log("DB connected successfully");
            return conn;
        })
        .catch((err) => {
            console.error("DB not connected", err);
            connectionPromise = null; // allow a retry on the next request
            throw err;
        });

    return connectionPromise;
};

export default DBconnection;
