
# Q3 - Nested Shadow DOM Testing

## Objective
To demonstrate nested Shadow DOM traversal, dynamic element identification, and accessibility-based element detection.

## Technologies Used
- HTML
- CSS
- JavaScript
- Web Components
- Shadow DOM

## Project Structure
- index.html - Interactive testing dashboard and Shadow DOM components.
- shadow-dom.js - Nested Shadow DOM traversal and element verification.
- ARIA_SYSTEM_PROMPT.txt - Accessibility-based locator instructions.

## Implementation
1. Created a Primary Component using an Open Shadow Root.
2. Created a Secondary Component using a Closed Shadow Root.
3. Generated a dynamic button ID at runtime.
4. Identified the button using its accessible name.
5. Captured the closed Shadow Root using controlled attachShadow instrumentation.
6. Added an interactive Submit Transaction button with loading and success feedback.

## Execution Results
- Primary Open Shadow Root: PASS
- Secondary Closed Shadow Root: PASS
- Dynamic Element Identification: PASS
- Accessible Name Verification: PASS
- Interactive Button: PASS

## Technical Limitation
A closed Shadow Root cannot normally be accessed through the host element's shadowRoot property. This local demonstration uses controlled attachShadow instrumentation before component creation to capture the closed root.

## Conclusion
The demonstration successfully shows nested Shadow DOM traversal, dynamic element identification, accessibility-based element verification, and interactive button behaviour.
