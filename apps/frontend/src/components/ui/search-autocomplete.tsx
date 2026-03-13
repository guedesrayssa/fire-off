'use client';

import { useState, useRef, useEffect } from 'react';
import { useMapSearch } from '@/contexts/map-search-context';

interface SearchAutocompleteProps {
  bgColor?: string;
  borderRadius?: string;
  className?: string;
}

interface AutocompleteSuggestion {
  placePrediction: {
    placeId: string;
    text: {
      text: string;
    };
    structuredFormat: {
      mainText: {
        text: string;
      };
      secondaryText: {
        text: string;
      };
    };
  };
}

interface PlaceDetails {
  id: string;
  displayName: {
    text: string;
  };
  formattedAddress: string;
  location: {
    latitude: number;
    longitude: number;
  };
  types: string[];
}

const GOOGLE_MAPS_API_KEY = process.env.NEXT_PUBLIC_GOOGLE_MAPS_API_KEY || '';

export function SearchAutocomplete({
  bgColor = 'bg-white',
  borderRadius = 'rounded-2xl',
  className = ''
}: SearchAutocompleteProps) {
  const [inputValue, setInputValue] = useState('');
  const [suggestions, setSuggestions] = useState<AutocompleteSuggestion[]>([]);
  const [isOpen, setIsOpen] = useState(false);
  const inputRef = useRef<HTMLInputElement>(null);
  const dropdownRef = useRef<HTMLDivElement>(null);
  const { setSearchLocation } = useMapSearch();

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

  const handleInputChange = async (value: string) => {
    setInputValue(value);

    if (!value.trim()) {
      setSuggestions([]);
      setIsOpen(false);
      return;
    }

    try {
      const response = await fetch('https://places.googleapis.com/v1/places:autocomplete', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'X-Goog-Api-Key': GOOGLE_MAPS_API_KEY,
        },
        body: JSON.stringify({
          input: value,
          includedRegionCodes: ['BR'],
          languageCode: 'pt-BR',
        }),
      });

      if (response.ok) {
        const data = await response.json();
        setSuggestions(data.suggestions || []);
        setIsOpen((data.suggestions || []).length > 0);
      } else {
        setSuggestions([]);
        setIsOpen(false);
      }
    } catch (error) {
      console.error('Erro ao buscar sugestões:', error);
      setSuggestions([]);
      setIsOpen(false);
    }
  };

  const handleSelectSuggestion = async (placeId: string, description: string) => {
    try {
      const response = await fetch(`https://places.googleapis.com/v1/places/${placeId}`, {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
          'X-Goog-Api-Key': GOOGLE_MAPS_API_KEY,
          'X-Goog-FieldMask': 'id,displayName,formattedAddress,location,types',
        },
      });

      if (response.ok) {
        const place: PlaceDetails = await response.json();
        
        setSearchLocation({
          placeId: place.id,
          name: place.displayName.text,
          address: place.formattedAddress,
          location: {
            lat: place.location.latitude,
            lng: place.location.longitude,
          },
          types: place.types,
        });
        
        setInputValue(place.displayName.text);
        setIsOpen(false);
        setSuggestions([]);
      }
    } catch (error) {
      console.error('Erro ao obter detalhes do local:', error);
    }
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
              key={suggestion.placePrediction.placeId}
              onClick={() => handleSelectSuggestion(
                suggestion.placePrediction.placeId, 
                suggestion.placePrediction.text.text
              )}
              className="w-full px-4 py-3 text-left hover:bg-gray-700/50 transition-colors text-sm text-gray-200 border-b border-gray-700/50 last:border-b-0"
            >
              <div className="flex items-start gap-3">
                <svg className="w-5 h-5 mt-0.5 text-gray-400 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17.657 16.657L13.414 20.9a1.998 1.998 0 01-2.827 0l-4.244-4.243a8 8 0 1111.314 0z" />
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 11a3 3 0 11-6 0 3 3 0 016 0z" />
                </svg>
                <div className="flex-1">
                  <div className="font-medium text-white">
                    {suggestion.placePrediction.structuredFormat.mainText.text}
                  </div>
                  <div className="text-xs text-gray-400 mt-0.5">
                    {suggestion.placePrediction.structuredFormat.secondaryText.text}
                  </div>
                </div>
              </div>
            </button>
          ))}
        </div>
      )}
    </div>
  );
}
