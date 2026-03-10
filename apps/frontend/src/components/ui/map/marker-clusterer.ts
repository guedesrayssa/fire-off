import { Renderer } from '@googlemaps/markerclusterer';

export class CustomMarkerClustererRenderer implements Renderer {
  render({ count, position }: { count: number; position: google.maps.LatLng }) {
    const color = count > 10 ? '#FF6B35' : count > 5 ? '#F7931E' : '#FFC300';

    const clusterDiv = document.createElement('div');
    clusterDiv.style.cssText = `
      width: 48px;
      height: 48px;
      min-width: 48px;
      min-height: 48px;
      border-radius: 50%;
      background: ${color};
      border: 3px solid white;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      font-family: Arial, sans-serif;
      font-weight: bold;
      font-size: 14px;
      box-shadow: 0 2px 6px rgba(0,0,0,0.3);
      cursor: pointer;
    `;
    clusterDiv.textContent = String(count);
    
    return new google.maps.marker.AdvancedMarkerElement({
      position,
      content: clusterDiv,
      zIndex: 1000 + count,
    });
  }
}