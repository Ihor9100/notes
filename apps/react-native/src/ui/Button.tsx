import { Pressable, StyleSheet, Text, type StyleProp, type ViewStyle } from 'react-native';

import { useColors } from './theme';

type Props = {
  label: string;
  onPress: () => void;
  disabled?: boolean;
  /** Filled buttons are for the screen's main action. */
  filled?: boolean;
  color?: string;
  style?: StyleProp<ViewStyle>;
};

export function Button({ label, onPress, disabled = false, filled = false, color, style }: Props) {
  const colors = useColors();
  return (
    <Pressable
      accessibilityRole="button"
      disabled={disabled}
      onPress={onPress}
      style={({ pressed }) => [
        styles.button,
        filled && { backgroundColor: colors.primary, paddingHorizontal: 24 },
        { opacity: disabled ? 0.4 : pressed ? 0.6 : 1 },
        style,
      ]}
    >
      <Text style={[styles.label, { color: color ?? (filled ? colors.onPrimary : colors.primary) }]}>
        {label}
      </Text>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  button: {
    minHeight: 48,
    minWidth: 48,
    paddingHorizontal: 12,
    paddingVertical: 8,
    borderRadius: 24,
    alignItems: 'center',
    justifyContent: 'center',
  },
  label: { fontSize: 16, fontWeight: '600', textAlign: 'center' },
});
