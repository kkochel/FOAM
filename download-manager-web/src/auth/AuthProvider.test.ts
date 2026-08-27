import {beforeEach, describe, expect, it, vi} from "vitest";

vi.mock("../api/httpClient.ts", () => ({axiosClient: {get: vi.fn(), post: vi.fn()}}));

const {axiosClient} = await import("../api/httpClient.ts");
const {handleSignIn, handleSignOut} = await import("./AuthProvider");

const post = axiosClient.post as ReturnType<typeof vi.fn>;

beforeEach(() => {
    vi.clearAllMocks();
});

describe("handleSignIn", () => {
    it("authenticates and navigates to the dashboard on 200", async () => {
        post.mockResolvedValue({status: 200});
        const setAuthenticated = vi.fn();
        const navigate = vi.fn();

        const status = await handleSignIn(setAuthenticated, navigate, {username: "alice", password: "secret"});

        expect(status).toBe(200);
        expect(post).toHaveBeenCalledWith("/api/auth/sign-in", {username: "alice", password: "secret"});
        expect(setAuthenticated).toHaveBeenCalledWith(true);
        expect(navigate).toHaveBeenCalledWith("/dashboard");
    });

    it("returns the error status and does not authenticate on failure", async () => {
        post.mockRejectedValue({response: {status: 401}});
        const setAuthenticated = vi.fn();
        const navigate = vi.fn();

        const status = await handleSignIn(setAuthenticated, navigate, {username: "alice", password: "wrong"});

        expect(status).toBe(401);
        expect(setAuthenticated).not.toHaveBeenCalled();
        expect(navigate).not.toHaveBeenCalled();
    });
});

describe("handleSignOut", () => {
    it("clears authentication and navigates home", async () => {
        post.mockResolvedValue({status: 200});
        const setAuthenticated = vi.fn();
        const navigate = vi.fn();

        handleSignOut(setAuthenticated, navigate);

        await vi.waitFor(() => {
            expect(post).toHaveBeenCalledWith("api/auth/sign-out");
            expect(setAuthenticated).toHaveBeenCalledWith(false);
            expect(navigate).toHaveBeenCalledWith("/");
        });
    });
});
