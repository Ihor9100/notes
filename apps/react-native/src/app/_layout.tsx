import { DarkTheme, DefaultTheme, Stack, ThemeProvider } from 'expo-router';
import { StatusBar } from 'expo-status-bar';
import { useEffect, useState } from 'react';
import { useColorScheme } from 'react-native';

import { useUserId } from '@/auth/useUserId';
import { connectFirebase } from '@/data/firebase';
import { type Repositories, RepositoriesContext, useRepositories } from '@/data/RepositoriesContext';
import { useColors } from '@/ui/theme';

/** The whole app: the sign-in screen or, for a signed-in user, the notes. */
export default function RootLayout() {
  const [repositories, setRepositories] = useState<Repositories>();
  const [error, setError] = useState<unknown>();
  useEffect(() => {
    connectFirebase().then(setRepositories, setError);
  }, []);

  if (error) throw error;
  if (!repositories) return null;
  return (
    <RepositoriesContext value={repositories}>
      <Navigation />
    </RepositoriesContext>
  );
}

function Navigation() {
  const isDark = useColorScheme() === 'dark';
  const { background, divider, primary, text } = useColors();
  const userId = useUserId(useRepositories().auth);
  if (userId === undefined) return null;

  const theme = isDark ? DarkTheme : DefaultTheme;
  return (
    <ThemeProvider
      value={{
        ...theme,
        colors: { ...theme.colors, background, card: background, border: divider, primary, text },
      }}
    >
      <StatusBar style="auto" />
      <Stack screenOptions={{ headerShown: false }}>
        <Stack.Protected guard={userId !== null}>
          <Stack.Screen name="(app)" />
        </Stack.Protected>
        <Stack.Protected guard={userId === null}>
          <Stack.Screen name="sign-in" />
        </Stack.Protected>
      </Stack>
    </ThemeProvider>
  );
}
