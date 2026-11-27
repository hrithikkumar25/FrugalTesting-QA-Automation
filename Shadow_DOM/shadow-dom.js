
function findNestedButton() {
    const primaryHost =
        document.querySelector("primary-component");

    if (!primaryHost) {
        throw new Error("Primary host not found");
    }

    // Step 1: Access the primary open Shadow Root
    const primaryRoot = primaryHost.shadowRoot;

    if (!primaryRoot) {
        throw new Error("Primary open Shadow Root not found");
    }

    const secondaryHost =
        primaryRoot.querySelector("secondary-component");

    if (!secondaryHost) {
        throw new Error("Secondary host not found");
    }

    // Step 2: Access the captured closed Shadow Root
    const secondaryRoot =
        window.closedRoots.get(secondaryHost);

    if (!secondaryRoot) {
        throw new Error("Captured closed Shadow Root not found");
    }

    // Step 3: Find button using its accessible name
    const button =
        Array.from(secondaryRoot.querySelectorAll("button"))
            .find(element =>
                element.getAttribute("aria-label") ===
                "Submit transaction"
            );

    if (!button) {
        throw new Error("Accessible button not found");
    }

    // Step 4: Verify button properties
    console.log("================================");
    console.log("SHADOW DOM TEST RESULTS");
    console.log("================================");

    console.log("Primary Shadow Root: PASS");
    console.log("Secondary Shadow Root: PASS");
    console.log("Dynamic Element ID:", button.id);
    console.log("Accessible Name:", button.getAttribute("aria-label"));
    console.log("Button Text:", button.textContent.trim());
    console.log("Button Enabled:", !button.disabled);

    console.log("Nested Shadow DOM traversal successful!");

    return button;
}

try {
    const button = findNestedButton();

    console.log("Final Result: ALL CHECKS PASSED");

} catch (error) {
    console.error("Shadow DOM test failed:", error.message);
}
