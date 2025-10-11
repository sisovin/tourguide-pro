// Type declarations for CSS modules and global types
declare module '*.css' {
    const content: { [className: string]: string };
    export default content;
}

declare module '*.scss' {
    const content: { [className: string]: string };
    export default content;
}

declare module '*.sass' {
    const content: { [className: string]: string };
    export default content;
}

// Global type declarations
declare global {
    namespace NodeJS {
        interface ProcessEnv {
            NEXT_PUBLIC_STRIPE_PUBLISHABLE_KEY?: string;
            NEXT_PUBLIC_MAPBOX_ACCESS_TOKEN?: string;
            // Add other environment variables as needed
        }
    }
}

export { };
