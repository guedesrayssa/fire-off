'use client';

import { useState, useRef, useEffect } from 'react';
import { useMapsLibrary } from '@vis.gl/react-google-maps';
import { useMapSearch } from '@/contexts/map-search-context';

interface SearchAutocompleteProps {
  bgColor?: string;
  borderRadius?: string;
  className?: string;
}

export function SearchAutocomplete({
  bgColor = 'bg-white',
  borderRadius = 'rounded-2xl',
  className = ''
}: SearchAutocompleteProps) {
  const [inputValue, setInputValue] = useState('');
  const [suggestions, setSuggestions] = useState<google.maps.places.AutocompletePrediction[]>([]);
  const [isOpen, setIsOpen] = useState(false);
  const inputRef = useRef<HTMLInputElement>(null);
  const dropdownRef = useRef<HTMLDivElement>(null);
  
  const places = useMapsLibrary('places');
  const { setSearchLocation } = useMapSearch();
  const [autocompleteService, setAutocompleteService] = useState<google.maps.places.AutocompleteService | null>(null);
  const [placesService, setPlacesService] = useState<google.maps.places.PlacesService | null>(null);

  useEffect(() => {
    if (!places) return;
    
    setAutocompleteService(new places.AutocompleteService());
    setPlacesService(new places.PlacesService(document.createElement('div')));
  }, [places]);

  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (
        dropdownRef.current && 
        !dropdownRef.current.contains(event.target as Node) &&
        !inputRef.current?.contains(event.target as Node)
      ) {
        setIsOpen(false);
      }
    };

    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const handleInputChange = (value: string) => {
    setInputValue(value);

    if (!value.trim() || !autocompleteService) {
      setSuggestions([]);
      setIsOpen(false);
      return;
    }

    autocompleteService.getPlacePredictions(
      {
        input: value,
        componentRestrictions: { country: 'br' },
      },
      (predictions, status) => {
        if (status === google.maps.places.PlacesServiceStatus.OK && predictions) {
          setSuggestions(predictions);
          setIsOpen(true);
        } else {
          setSuggestions([]);
          setIsOpen(false);
        }
      }
    );
  };

  const handleSelectSuggestion = (placeId: string, description: string) => {
    if (!placesService) return;

    placesService.getDetails(
      {
        placeId,
        fields: ['name', 'formatted_address', 'geometry', 'types'],
      },
      (place, status) => {
        if (status === google.maps.places.PlacesServiceStatus.OK && place?.geometry?.location) {
          setSearchLocation({
            placeId,
            name: place.name || description,
            address: place.formatted_address || description,
            location: {
              lat: place.geometry.location.lat(),
              lng: place.geometry.location.lng(),
            },
            types: place.types,
          });
          
          setInputValue(place.name || description);
          setIsOpen(false);
          setSuggestions([]);
        }
      }
    );
  };

  return (
    <div className={`relative flex-1 min-w-50 ${className}`}>
      <span className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 z-10">
        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
        </svg>
      </span>
      
      <input
        ref={inputRef}
        type="text"
        placeholder="Buscar"
        value={inputValue}
        onChange={(e) => handleInputChange(e.target.value)}
        onFocus={() => {
          if (suggestions.length > 0) setIsOpen(true);
        }}
        className={`w-full ${bgColor} border border-gray-700 ${borderRadius} py-2.5 pl-10 pr-4 text-sm text-gray-200 placeholder-gray-500 focus:outline-none focus:border-emerald-500/50 focus:ring-1 focus:ring-emerald-500/50`}
      />

      {isOpen && suggestions.length > 0 && (
        <div 
          ref={dropdownRef}
          className={`absolute top-full left-0 right-0 mt-2 ${bgColor} border border-gray-700 ${borderRadius} shadow-xl max-h-80 overflow-y-auto z-50`}
        >
          {suggestions.map((suggestion) => (
            <button
              key={suggestion.place_id}
              onClick={() => handleSelectSuggestion(suggestion.place_id, suggestion.description)}
              className="w-full px-4 py-3 text-left hover:bg-gray-700/50 transition-colors text-sm text-gray-200 border-b border-gray-700/50 last:border-b-0"
            >
              <div className="flex items-start gap-3">
                <svg className="w-5 h-5 mt-0.5 text-gray-400 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17.657 16.657L13.414 20.9a1.998 1.998 0 01-2.827 0l-4.244-4.243a8 8 0 1111.314 0z" />
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 11a3 3 0 11-6 0 3 3 0 016 0z" />
                </svg>
                <div className="flex-1">
                  <div className="font-medium text-white">{suggestion.structured_formatting.main_text}</div>
                  <div className="text-xs text-gray-400 mt-0.5">{suggestion.structured_formatting.secondary_text}</div>
                </div>
              </div>
            </button>
          ))}
        </div>
      )}
    </div>
  );
}
