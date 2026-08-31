import {afterEach, beforeEach, describe, expect, it} from "vitest";
import MockAdapter from "axios-mock-adapter";
import {axiosClient} from "./httpClient";

// axios-mock-adapter intercepts at the adapter level, so the real axiosClient
// interceptors (token refresh / redirect) still run — that is exactly what we test.
let mock: MockAdapter;
let originalLocation: Location;

beforeEach(() => {
    mock = new MockAdapter(axiosClient);
    originalLocation = window.location;
    // window.location is not writable in jsdom; replace it so we can assert redirects.
    Object.defineProperty(window, "location", {
        value: {href: ""},
        writable: true,
        configurable: true,
    });
});

afterEach(() => {
    mock.restore();
    Object.defineProperty(window, "location", {
        value: originalLocation,
        writable: true,
        configurable: true,
    });
});

describe("axiosClient interceptor", () => {
    it("passes a successful response through unchanged", async () => {
        mock.onGet("/data").reply(200, {ok: true});

        const response = await axiosClient.get("/data");

        expect(response.data).toEqual({ok: true});
    });

    it("refreshes the token and retries the original request on 412", async () => {
        mock.onPost("/api/auth/refresh-token").reply(200);
        mock.onGet("/data").replyOnce(412);
        mock.onGet("/data").replyOnce(200, {retried: true});

        const response = await axiosClient.get("/data");

        expect(response.data).toEqual({retried: true});
        const refreshCalls = mock.history.post.filter(c => c.url === "/api/auth/refresh-token");
        expect(refreshCalls).toHaveLength(1);
        // original request + retry
        expect(mock.history.get.filter(c => c.url === "/data")).toHaveLength(2);
    });

    it("redirects to /sign-in on 403 and rejects", async () => {
        mock.onGet("/secret").reply(403);

        await expect(axiosClient.get("/secret")).rejects.toBeDefined();

        expect(window.location.href).toBe("/sign-in");
    });

    it("rejects other errors without redirecting or retrying", async () => {
        mock.onGet("/boom").reply(500);

        await expect(axiosClient.get("/boom")).rejects.toMatchObject({
            response: {status: 500},
        });
        expect(window.location.href).toBe("");
    });

    it("rejects network errors (no response) without throwing in the interceptor", async () => {
        mock.onGet("/unreachable").networkError();

        await expect(axiosClient.get("/unreachable")).rejects.toBeDefined();
        expect(window.location.href).toBe("");
    });
});
