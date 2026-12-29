import { useRef } from 'react';
import { KeyboardAvoidingView, ScrollView, StyleSheet, Text, type TextInputInstance } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';

import { useRepositories } from '@/data/RepositoriesContext';
import { Button } from '@/ui/Button';
import { authErrors, strings } from '@/ui/strings';
import { ErrorText, TextField } from '@/ui/TextField';
import { useColors } from '@/ui/theme';

import { useAuthForm } from './useAuthForm';

export function AuthScreen() {
  const colors = useColors();
  const form = useAuthForm(useRepositories().auth);
  const passwordInput = useRef<TextInputInstance>(null);

  return (
    <SafeAreaView style={styles.fill}>
      <KeyboardAvoidingView behavior="padding" style={styles.fill}>
        <ScrollView contentContainerStyle={styles.content} keyboardShouldPersistTaps="handled">
          <Text accessibilityRole="header" style={[styles.heading, { color: colors.text }]}>
            {strings.notes}
          </Text>
          <TextField
            label={strings.email}
            initialValue={form.email}
            onChangeText={form.changeEmail}
            autoCapitalize="none"
            autoComplete="email"
            autoCorrect={false}
            keyboardType="email-address"
            returnKeyType="next"
            submitBehavior="submit"
            onSubmitEditing={() => passwordInput.current?.focus()}
            style={styles.item}
          />
          <TextField
            ref={passwordInput}
            label={strings.password}
            initialValue={form.password}
            onChangeText={form.changePassword}
            autoCapitalize="none"
            autoComplete={form.isSignUp ? 'new-password' : 'current-password'}
            autoCorrect={false}
            secureTextEntry
            returnKeyType="done"
            onSubmitEditing={form.submit}
            style={styles.item}
          />
          {form.error ? <ErrorText>{authErrors[form.error]}</ErrorText> : null}
          <Button
            filled
            label={form.isSignUp ? strings.signUp : strings.signIn}
            disabled={!form.canSubmit}
            onPress={form.submit}
            style={styles.item}
          />
          <Button
            label={form.isSignUp ? strings.switchToSignIn : strings.switchToSignUp}
            disabled={form.isLoading}
            onPress={form.toggleMode}
          />
        </ScrollView>
      </KeyboardAvoidingView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  fill: { flex: 1 },
  content: { flexGrow: 1, alignItems: 'center', justifyContent: 'center', padding: 24, gap: 16 },
  heading: { fontSize: 32 },
  item: { width: '100%', maxWidth: 480 },
});
