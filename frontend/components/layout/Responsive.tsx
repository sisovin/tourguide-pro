import React from 'react';
import { responsivePatterns, getResponsiveGridCols, getResponsiveTextSize } from '@/lib/utils/responsive';

interface ResponsiveContainerProps {
    children: React.ReactNode;
    className?: string;
    maxWidth?: 'sm' | 'md' | 'lg' | 'xl' | '2xl' | 'full';
}

export const ResponsiveContainer: React.FC<ResponsiveContainerProps> = ({
    children,
    className = '',
    maxWidth = 'full'
}) => {
    const maxWidthClasses = {
        sm: 'max-w-sm',
        md: 'max-w-md',
        lg: 'max-w-lg',
        xl: 'max-w-xl',
        '2xl': 'max-w-2xl',
        full: 'max-w-full'
    };

    return (
        <div className={`${responsivePatterns.containerResponsive} ${maxWidthClasses[maxWidth]} ${className}`}>
            {children}
        </div>
    );
};

interface ResponsiveGridProps {
    children: React.ReactNode;
    cols?: number;
    responsiveCols?: {
        sm?: number;
        md?: number;
        lg?: number;
        xl?: number;
    };
    gap?: 'sm' | 'md' | 'lg' | 'xl';
    className?: string;
}

export const ResponsiveGrid: React.FC<ResponsiveGridProps> = ({
    children,
    cols = 1,
    responsiveCols = {},
    gap = 'md',
    className = ''
}) => {
    const gapClasses = {
        sm: 'gap-2',
        md: 'gap-4',
        lg: 'gap-6',
        xl: 'gap-8'
    };

    const gridClasses = getResponsiveGridCols(cols);

    return (
        <div className={`grid ${gridClasses} ${gapClasses[gap]} ${className}`}>
            {children}
        </div>
    );
};

interface ResponsiveFlexProps {
    children: React.ReactNode;
    direction?: 'row' | 'col';
    responsiveDirection?: {
        sm?: 'row' | 'col';
        md?: 'row' | 'col';
        lg?: 'row' | 'col';
    };
    justify?: 'start' | 'center' | 'end' | 'between' | 'around';
    align?: 'start' | 'center' | 'end' | 'stretch';
    wrap?: boolean;
    gap?: 'sm' | 'md' | 'lg' | 'xl';
    className?: string;
}

export const ResponsiveFlex: React.FC<ResponsiveFlexProps> = ({
    children,
    direction = 'row',
    responsiveDirection = {},
    justify = 'start',
    align = 'stretch',
    wrap = false,
    gap = 'md',
    className = ''
}) => {
    const directionClasses = [`flex-${direction}`];
    const justifyClasses = `justify-${justify}`;
    const alignClasses = `items-${align}`;
    const wrapClasses = wrap ? 'flex-wrap' : '';
    const gapClasses = `gap-${gap === 'sm' ? '2' : gap === 'md' ? '4' : gap === 'lg' ? '6' : '8'}`;

    // Add responsive direction classes
    Object.entries(responsiveDirection).forEach(([bp, dir]) => {
        directionClasses.push(`${bp}:flex-${dir}`);
    });

    return (
        <div className={`flex ${directionClasses.join(' ')} ${justifyClasses} ${alignClasses} ${wrapClasses} ${gapClasses} ${className}`}>
            {children}
        </div>
    );
};

interface ResponsiveTextProps {
    children: React.ReactNode;
    size?: 'xs' | 'sm' | 'base' | 'lg' | 'xl' | '2xl' | '3xl';
    responsiveSize?: {
        sm?: 'xs' | 'sm' | 'base' | 'lg' | 'xl' | '2xl' | '3xl';
        md?: 'xs' | 'sm' | 'base' | 'lg' | 'xl' | '2xl' | '3xl';
        lg?: 'xs' | 'sm' | 'base' | 'lg' | 'xl' | '2xl' | '3xl';
    };
    align?: 'left' | 'center' | 'right';
    responsiveAlign?: {
        sm?: 'left' | 'center' | 'right';
        md?: 'left' | 'center' | 'right';
        lg?: 'left' | 'center' | 'right';
    };
    weight?: 'normal' | 'medium' | 'semibold' | 'bold';
    color?: 'gray' | 'blue' | 'green' | 'red';
    className?: string;
}

export const ResponsiveText: React.FC<ResponsiveTextProps> = ({
    children,
    size = 'base',
    responsiveSize = {},
    align = 'left',
    responsiveAlign = {},
    weight = 'normal',
    color = 'gray',
    className = ''
}) => {
    const sizeClasses = getResponsiveTextSize(size, responsiveSize);
    const alignClasses = [`text-${align}`];
    const weightClasses = `font-${weight}`;
    const colorClasses = `text-${color}-900`;

    // Add responsive alignment classes
    Object.entries(responsiveAlign).forEach(([bp, alignment]) => {
        alignClasses.push(`${bp}:text-${alignment}`);
    });

    return (
        <div className={`${sizeClasses} ${alignClasses.join(' ')} ${weightClasses} ${colorClasses} ${className}`}>
            {children}
        </div>
    );
};

interface ResponsiveCardProps {
    children: React.ReactNode;
    padding?: 'sm' | 'md' | 'lg' | 'xl';
    shadow?: 'sm' | 'md' | 'lg' | 'xl';
    rounded?: 'sm' | 'md' | 'lg' | 'xl' | 'full';
    className?: string;
    onClick?: () => void;
}

export const ResponsiveCard: React.FC<ResponsiveCardProps> = ({
    children,
    padding = 'md',
    shadow = 'sm',
    rounded = 'lg',
    className = '',
    onClick
}) => {
    const paddingClasses = `p-${padding === 'sm' ? '3' : padding === 'md' ? '4' : padding === 'lg' ? '6' : '8'}`;
    const shadowClasses = `shadow-${shadow}`;
    const roundedClasses = `rounded-${rounded}`;

    const cardClasses = `bg-white ${paddingClasses} ${shadowClasses} ${roundedClasses} ${onClick ? 'cursor-pointer hover:shadow-md transition-shadow' : ''} ${className}`;

    return (
        <div className={cardClasses} onClick={onClick}>
            {children}
        </div>
    );
};

interface ResponsiveButtonProps {
    children: React.ReactNode;
    variant?: 'primary' | 'secondary' | 'outline' | 'ghost';
    size?: 'sm' | 'md' | 'lg';
    fullWidth?: boolean;
    responsiveFullWidth?: {
        sm?: boolean;
        md?: boolean;
        lg?: boolean;
    };
    disabled?: boolean;
    loading?: boolean;
    onClick?: () => void;
    className?: string;
}

export const ResponsiveButton: React.FC<ResponsiveButtonProps> = ({
    children,
    variant = 'primary',
    size = 'md',
    fullWidth = false,
    responsiveFullWidth = {},
    disabled = false,
    loading = false,
    onClick,
    className = ''
}) => {
    const baseClasses = 'inline-flex items-center justify-center font-medium rounded-md transition-colors focus:outline-none focus:ring-2 focus:ring-offset-2 disabled:opacity-50 disabled:cursor-not-allowed';

    const variantClasses = {
        primary: 'bg-blue-600 text-white hover:bg-blue-700 focus:ring-blue-500',
        secondary: 'bg-gray-600 text-white hover:bg-gray-700 focus:ring-gray-500',
        outline: 'border border-gray-300 bg-white text-gray-700 hover:bg-gray-50 focus:ring-blue-500',
        ghost: 'text-gray-700 hover:bg-gray-100 focus:ring-blue-500'
    };

    const sizeClasses = {
        sm: 'px-3 py-1.5 text-sm',
        md: 'px-4 py-2 text-base',
        lg: 'px-6 py-3 text-lg'
    };

    const widthClasses = fullWidth ? 'w-full' : 'w-auto';
    const responsiveWidthClasses = Object.entries(responsiveFullWidth)
        .map(([bp, isFull]) => `${bp}:${isFull ? 'w-full' : 'w-auto'}`)
        .join(' ');

    const buttonClasses = `${baseClasses} ${variantClasses[variant]} ${sizeClasses[size]} ${widthClasses} ${responsiveWidthClasses} ${className}`;

    return (
        <button
            className={buttonClasses}
            disabled={disabled || loading}
            onClick={onClick}
        >
            {loading && (
                <svg className="animate-spin -ml-1 mr-2 h-4 w-4" fill="none" viewBox="0 0 24 24">
                    <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
                    <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                </svg>
            )}
            {children}
        </button>
    );
};

// Higher-order component for responsive behavior
export function withResponsive<P extends object>(
    Component: React.ComponentType<P>,
    responsiveProps: Partial<Record<string, unknown>> = {}
) {
    const WrappedComponent = React.forwardRef<React.ComponentRef<typeof Component>, P>((props, ref) => (
        <Component {...(props as P)} {...responsiveProps} ref={ref} />
    ));
    WrappedComponent.displayName = `withResponsive(${Component.displayName || Component.name || 'Component'})`;
    return WrappedComponent;
}
