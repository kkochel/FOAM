import {describe, expect, it, vi} from "vitest";

// consts.ts imports axiosClient from the http client module.
vi.mock("../api/httpClient.ts", () => ({axiosClient: {get: vi.fn(), post: vi.fn()}}));

const {axiosClient} = await import("../api/httpClient.ts");
const {DatasetStatus, disableExportButton, EXPORT_STARTED, fetchData, postData} = await import("./consts");

const get = axiosClient.get as ReturnType<typeof vi.fn>;
const post = axiosClient.post as ReturnType<typeof vi.fn>;

describe("fetchData", () => {
    it("GETs the href and unwraps response.data", async () => {
        get.mockResolvedValue({data: {id: 1}});

        const result = await fetchData<{id: number}>("/api/datasets");

        expect(get).toHaveBeenCalledWith("/api/datasets");
        expect(result).toEqual({id: 1});
    });
});

describe("postData", () => {
    it("POSTs the body and unwraps response.data", async () => {
        post.mockResolvedValue({data: "queued"});

        const result = await postData<{datasetId: string}, string>("/api/export", {datasetId: "abc"});

        expect(post).toHaveBeenCalledWith("/api/export", {datasetId: "abc"});
        expect(result).toBe("queued");
    });
});

describe("disableExportButton", () => {
    it("enables export for available datasets", () => {
        expect(disableExportButton(DatasetStatus.available)).toBe(false);
    });

    it("disables export for revoked datasets", () => {
        expect(disableExportButton(DatasetStatus.revoked)).toBe(true);
    });

    it("throws for an unhandled status", () => {
        expect(() => disableExportButton("unknown" as never)).toThrowError(/not been handled/);
    });
});

describe("constants", () => {
    it("exposes the export-started message", () => {
        expect(EXPORT_STARTED).toBe("Export to the outbox has begun");
    });
});
