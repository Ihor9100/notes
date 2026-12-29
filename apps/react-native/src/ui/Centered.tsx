import type { PropsWithChildren } from 'react';
import { ActivityIndicator, StyleSheet, Text, View } from 'react-native';

import { strings } from './strings';
import { useColors } from './theme';

/** A message, or anything else, in the middle of the screen. */
export function Centered({ message, children }: PropsWithChildren<{ message?: string }>) {
  const colors = useColors();
  return (
    <View style={styles.centered}>
      {message ? <Text style={[styles.message, { color: colors.text }]}>{message}</Text> : null}
      {children}
    </View>
  );
}

export function Loading() {
  const colors = useColors();
  return (
    <Centered>
      <ActivityIndicator accessibilityLabel={strings.loading} color={colors.primary} size="large" />
    </Centered>
  );
}

const styles = StyleSheet.create({
  centered: { flex: 1, alignItems: 'center', justifyContent: 'center', padding: 24, gap: 8 },
  message: { fontSize: 16, textAlign: 'center' },
});
