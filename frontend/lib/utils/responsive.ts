// Responsive design utilities for TourGuide Pro

export const responsivePatterns = {
    containerResponsive: 'w-full max-w-7xl mx-auto px-4 sm:px-6 lg:px-8',
    textResponsive: 'text-sm sm:text-base lg:text-lg',
    spacingResponsive: 'p-4 sm:p-6 lg:p-8',
    gridResponsive: 'grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4 sm:gap-6 lg:gap-8',
};

export const getResponsiveGridCols = (baseCols: number): string => {
    const breakpoints = {
        sm: Math.min(baseCols, 2),
        md: Math.min(baseCols, 3),
        lg: Math.min(baseCols, 4),
        xl: baseCols,
    };

    return `grid-cols-1 sm:grid-cols-${breakpoints.sm} md:grid-cols-${breakpoints.md} lg:grid-cols-${breakpoints.lg} xl:grid-cols-${breakpoints.xl}`;
};

export const getResponsiveTextSize = (
    size: 'xs' | 'sm' | 'base' | 'lg' | 'xl' | '2xl' | '3xl',
    responsiveSize?: {
        sm?: 'xs' | 'sm' | 'base' | 'lg' | 'xl' | '2xl' | '3xl';
        md?: 'xs' | 'sm' | 'base' | 'lg' | 'xl' | '2xl' | '3xl';
        lg?: 'xs' | 'sm' | 'base' | 'lg' | 'xl' | '2xl' | '3xl';
    }
): string => {
    const baseSizes = {
        xs: 'text-xs',
        sm: 'text-sm',
        base: 'text-base',
        lg: 'text-lg',
        xl: 'text-xl',
        '2xl': 'text-2xl',
        '3xl': 'text-3xl',
    };

    let classes = baseSizes[size] || baseSizes.base;

    // Add responsive size classes
    if (responsiveSize) {
        Object.entries(responsiveSize).forEach(([breakpoint, sizeValue]) => {
            if (sizeValue) {
                classes += ` ${breakpoint}:${baseSizes[sizeValue]}`;
            }
        });
    }

    return classes;
};

export const responsiveBreakpoints = {
    sm: 640,
    md: 768,
    lg: 1024,
    xl: 1280,
    '2xl': 1536,
};

export const useResponsive = () => {
    // This would typically use a hook to detect screen size
    // For now, return static responsive utilities
    return {
        isMobile: typeof window !== 'undefined' && window.innerWidth < responsiveBreakpoints.md,
        isTablet: typeof window !== 'undefined' && window.innerWidth >= responsiveBreakpoints.md && window.innerWidth < responsiveBreakpoints.lg,
        isDesktop: typeof window !== 'undefined' && window.innerWidth >= responsiveBreakpoints.lg,
    };
};
