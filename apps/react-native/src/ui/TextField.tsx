import { type Ref, useState } from 'react';
import {
  StyleSheet,
  Text,
  TextInput,
  View,
  type StyleProp,
  type TextInputInstance,
  type TextInputProps,
  type ViewStyle,
} from 'react-native';

import { useColors } from './theme';

type Props = Omit<TextInputProps, 'style' | 'value' | 'defaultValue'> & {
  ref?: Ref<TextInputInstance>;
  label: string;
  initialValue: string;
  error?: string | null;
  style?: StyleProp<ViewStyle>;
};

/**
 * A text input with a visible label above it and, if needed, an error below it.
 *
 * The native field owns its text and only reports changes. Setting the text from React state on
 * every change (`value`) can arrive late and lose letters when somebody types fast.
 */
export function TextField({ label, initialValue, error, style, ...input }: Props) {
  const colors = useColors();
  const [defaultValue] = useState(initialValue);
  return (
    <View style={style}>
      {/* The input has the same label, so screen readers need to hear it only once. */}
      <Text
        accessibilityElementsHidden
        importantForAccessibility="no"
        style={[styles.label, { color: colors.secondaryText }]}
      >
        {label}
      </Text>
      <TextInput
        accessibilityLabel={label}
        defaultValue={defaultValue}
        cursorColor={colors.primary}
        selectionColor={colors.primary}
        style={[
          styles.input,
          input.multiline && styles.multiline,
          { color: colors.text, borderColor: error ? colors.error : colors.border },
        ]}
        {...input}
      />
      {error ? <ErrorText>{error}</ErrorText> : null}
    </View>
  );
}

/** Screen readers read it out when it appears. */
export function ErrorText({ children }: { children: string }) {
  const colors = useColors();
  return (
    <Text accessibilityRole="alert" accessibilityLiveRegion="polite" style={{ color: colors.error }}>
      {children}
    </Text>
  );
}

const styles = StyleSheet.create({
  label: { fontSize: 14, marginBottom: 4 },
  input: {
    minHeight: 48,
    paddingHorizontal: 12,
    paddingVertical: 10,
    borderWidth: 1,
    borderRadius: 8,
    fontSize: 17,
  },
  multiline: { flex: 1, textAlignVertical: 'top' },
});
