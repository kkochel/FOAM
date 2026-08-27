import {describe, expect, it} from "vitest";
import {render, screen} from "@testing-library/react";
import {MemoryRouter} from "react-router-dom";
import {HomeContent} from "./HomeContent";
import {Footer} from "../common/Footer";

describe("home page", () => {
    it("renders the FAQ content (react-bootstrap ListGroup)", () => {
        render(<HomeContent/>);
        expect(screen.getByText("FAQ")).toBeTruthy();
        expect(screen.getByText("I can't log into the application")).toBeTruthy();
    });

    it("renders the footer with a declaration link (react-router Link + asset import)", () => {
        render(<MemoryRouter><Footer/></MemoryRouter>);
        const link = screen.getByRole("link", {name: "Declaration of availability"}) as HTMLAnchorElement;
        expect(link.getAttribute("href")).toBe("/declaration");
        expect(screen.getByRole("img")).toBeTruthy();
    });
});
