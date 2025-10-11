'use client'

import { useEffect, useRef, useState } from 'react'
import mapboxgl from 'mapbox-gl'

interface MapboxMapProps {
    center?: [number, number]
    zoom?: number
    markers?: Array<{
        id: string
        coordinates: [number, number]
        title?: string
        description?: string
    }>
    onMarkerClick?: (marker: { id: string; coordinates: [number, number]; title?: string; description?: string }) => void
    className?: string
}

export function MapboxMap({
    center = [-74.5, 40],
    zoom = 9,
    markers = [],
    onMarkerClick,
    className = 'w-full h-96'
}: MapboxMapProps) {
    const mapContainer = useRef<HTMLDivElement>(null)
    const map = useRef<mapboxgl.Map | null>(null)
    const [mapboxToken] = useState(process.env.NEXT_PUBLIC_MAPBOX_ACCESS_TOKEN || '')

    useEffect(() => {
        if (!mapContainer.current || !mapboxToken) return

        // Load Mapbox CSS dynamically
        if (typeof window !== 'undefined') {
            const link = document.createElement('link')
            link.href = 'https://api.mapbox.com/mapbox-gl-js/v2.15.0/mapbox-gl.css'
            link.rel = 'stylesheet'
            document.head.appendChild(link)
        }

        mapboxgl.accessToken = mapboxToken

        map.current = new mapboxgl.Map({
            container: mapContainer.current,
            style: 'mapbox://styles/mapbox/streets-v12',
            center: center,
            zoom: zoom
        })

        // Add navigation control
        map.current.addControl(new mapboxgl.NavigationControl(), 'top-right')

        // Add markers
        markers.forEach(marker => {
            const markerElement = new mapboxgl.Marker()
                .setLngLat(marker.coordinates)
                .addTo(map.current!)

            if (marker.title) {
                const popup = new mapboxgl.Popup({ offset: 25 })
                    .setHTML(`<h3>${marker.title}</h3>${marker.description ? `<p>${marker.description}</p>` : ''}`)

                markerElement.setPopup(popup)
            }

            // Add click handler
            if (onMarkerClick) {
                markerElement.getElement().addEventListener('click', () => {
                    onMarkerClick(marker)
                })
            }
        })

        return () => {
            map.current?.remove()
        }
    }, [center, zoom, markers, onMarkerClick, mapboxToken])

    if (!mapboxToken) {
        return (
            <div className={`${className} flex items-center justify-center bg-gray-100 rounded-lg`}>
                <p className="text-gray-500">Mapbox access token not configured</p>
            </div>
        )
    }

    return <div ref={mapContainer} className={className} />
}
