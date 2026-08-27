import {describe, expect, it, vi} from "vitest";
import {fireEvent, render, screen} from "@testing-library/react";
import {MemoryRouter} from "react-router-dom";

// SignInForm -> AuthContext -> the http client module.
vi.mock("../api/httpClient.ts", () => ({axiosClient: {get: vi.fn(), post: vi.fn()}}));

const {SignInForm} = await import("./SignInForm");

const renderForm = () => render(<MemoryRouter><SignInForm/></MemoryRouter>);

describe("SignInForm", () => {
    it("renders the username and password fields (react-bootstrap Form)", () => {
        renderForm();
        expect(screen.getByText("Username")).toBeTruthy();
        expect(screen.getByText("Password")).toBeTruthy();
        expect(screen.getByPlaceholderText("login")).toBeTruthy();
        expect(screen.getByPlaceholderText("password")).toBeTruthy();
    });

    it("keeps the sign in button disabled until both fields are filled", () => {
        renderForm();
        const button = screen.getByRole("button", {name: "Sign in"}) as HTMLButtonElement;
        expect(button.disabled).toBe(true);

        fireEvent.change(screen.getByPlaceholderText("login"), {target: {value: "alice"}});
        expect(button.disabled).toBe(true);

        fireEvent.change(screen.getByPlaceholderText("password"), {target: {value: "secret"}});
        expect(button.disabled).toBe(false);
    });
});
