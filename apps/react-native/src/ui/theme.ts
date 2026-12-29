import { useColorScheme } from 'react-native';

const light = {
  background: '#FFFFFF',
  text: '#191C1A',
  secondaryText: '#5A625D',
  border: '#737B76',
  divider: '#DCE2DD',
  primary: '#2F6B4F',
  onPrimary: '#FFFFFF',
  error: '#B3261E',
};

const dark: typeof light = {
  background: '#101412',
  text: '#E1E4E0',
  secondaryText: '#A9B1AC',
  border: '#8A938D',
  divider: '#2D332F',
  primary: '#98D4B3',
  onPrimary: '#003825',
  error: '#F2B8B5',
};

/** The colours for the phone's current light or dark mode. */
export function useColors() {
  return useColorScheme() === 'dark' ? dark : light;
}
