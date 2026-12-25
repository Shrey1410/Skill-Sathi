# Frontend Specification

This document defines the frontend standards for the SkillSathi platform. Follow it when planning, designing, or implementing any frontend page or component. If a future requirement conflicts with this specification or leaves an important design or behavior choice open, clarify it with the product owner before making that decision.

## 1. Visual Theme

- Use a strictly black-and-white visual theme throughout the platform.
- White should be the primary background color.
- Use black for foreground content and interface treatments such as text, borders, icons, and controls.
- Keep the palette monochrome. Do not introduce additional colors without first asking for approval.
- Maintain clear contrast and readable text in every state, including hover, focus, disabled, loading, and error states.

## 2. Project Organization

- Put all application pages in the `frontend/src/pages/` folder. Each page should represent a route-level view.
- Put reusable UI components in the `frontend/src/components/` folder. When a UI element is shared or is likely to be reused, implement it as a component there rather than duplicating it across pages.
- Keep page-specific composition and behavior in the relevant page; keep shared presentation and behavior in reusable components.
- Keep global state setup and Redux slices in a clearly organized state area under `frontend/src/store`
- Use clear, consistent file and export names that reflect each module's responsibility.

## 3. Routing

- Every page must be mapped to an explicit, appropriate route.
- Use the existing React Router dependency for client-side routing.
- Keep route definitions centralized and easy to review. Avoid linking to a page that has not been registered as a route.
- Provide an intentional not-found route or fallback for unknown paths.
- Use semantic navigation links for route changes and ensure routes remain usable on mobile and desktop.

## 4. Global State

- Use Redux Toolkit for application-wide state management.
- Integrate the store with React Redux and keep state logic in focused slices organized by feature or domain.
- Keep local, short-lived presentation state local to a component when it does not need to be shared; use the global store for state that must be shared across pages or application features.
- Keep state and actions typed with the project's TypeScript conventions.

## 5. Styling and UI Libraries

- Tailwind CSS is the only allowed frontend styling library.
- Do not add or use other frontend CSS or component libraries, including CSS frameworks or prebuilt component kits.
- Implement styling with Tailwind utility classes and the project's Tailwind setup. Do not create separate CSS styling systems for components.
- Do not add another styling dependency without asking first.

## 6. Responsive Design

- Design and implement every page and component mobile-first.
- Start with a usable small-screen layout, then add responsive adaptations for medium and large screens using Tailwind breakpoints.
- Ensure content, navigation, forms, controls, and interactive elements fit and work at supported viewport sizes without unintended horizontal overflow.
- Check touch target size, readable typography, spacing, and interaction behavior on small screens as part of each page/component design.
- Responsive behavior is required for every page and reusable component, not only for the overall application shell.

## 7. Clarification Before Decisions

- Ask the product owner before making any design-related or logic-related decision that is not specified by the requirements or this document.
- This includes unresolved choices about page content and hierarchy, component behavior, interactions, validation, navigation flow, responsive behavior, and state ownership.
- When clarification is needed, describe the specific open decision and provide concise options where practical. Do not silently establish a new product convention.
- Continue with details that are already specified; ask only about the unresolved decision.

## 8. Implementation Checklist

Before considering a page or component ready, confirm that:

- It follows the black-and-white theme with a white primary background.
- It is located in `pages/` if it is a route-level page, or in `components/` if it is reusable UI.
- Its page route is registered and navigable.
- Shared application state uses Redux Toolkit where appropriate.
- Styling uses Tailwind CSS only.
- It was designed mobile-first and adapts to medium and large screens.
- Any unspecified design or behavior decisions were clarified before implementation.
