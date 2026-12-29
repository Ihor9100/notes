import { Stack, usePreventRemove, useRouter } from 'expo-router';
import { useHeaderHeight } from 'expo-router/react-navigation';
import { Alert, KeyboardAvoidingView, StyleSheet, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';

import { MAX_TEXT_LENGTH, MAX_TITLE_LENGTH } from '@/data/NotesRepository';
import { useRepositories } from '@/data/RepositoriesContext';
import { Button } from '@/ui/Button';
import { Centered, Loading } from '@/ui/Centered';
import { strings } from '@/ui/strings';
import { TextField } from '@/ui/TextField';
import { useColors } from '@/ui/theme';

import { useEditor } from './useEditor';

/** Edits the note with `noteId`, or a new note when it is null. */
export function EditorScreen({ noteId }: { noteId: string | null }) {
  const colors = useColors();
  const router = useRouter();
  const headerHeight = useHeaderHeight();
  const editor = useEditor(noteId, useRepositories().notes);

  // Covers every way out: the back button, the back gesture and Android's back key.
  const allowRemove = usePreventRemove(editor.hasChanges, () =>
    confirm(strings.discardQuestion, strings.discard, () => close(editor.discard())),
  );

  // Closes in the same step as the change, not later in an effect: on Android, react-native-screens
  // can crash when a screen is removed right after its header has changed.
  function close(isFinished: boolean) {
    if (!isFinished) return;
    allowRemove();
    router.back();
  }

  return (
    <SafeAreaView edges={['bottom', 'left', 'right']} style={styles.fill}>
      <Stack.Screen
        options={{
          title: noteId === null ? strings.newNote : strings.editNote,
          headerBackTitle: strings.back,
          // On iOS the header is transparent, which suits lists but would cover the title field.
          headerTransparent: false,
          headerRight: () => (
            <View style={styles.actions}>
              {noteId !== null && (
                <Button
                  label={strings.delete}
                  color={colors.error}
                  disabled={editor.status !== 'editing'}
                  onPress={() => confirm(strings.deleteQuestion, strings.delete, () => close(editor.remove()))}
                />
              )}
              <Button label={strings.save} disabled={!editor.canSave} onPress={() => close(editor.save())} />
            </View>
          ),
        }}
      />
      {editor.status === 'loading' && <Loading />}
      {editor.status === 'error' && <Centered message={strings.noteError} />}
      {(editor.status === 'editing' || editor.status === 'done') && (
        <KeyboardAvoidingView
          behavior="padding"
          keyboardVerticalOffset={headerHeight}
          style={styles.fields}
        >
          <TextField
            label={strings.title}
            initialValue={editor.title}
            onChangeText={editor.setTitle}
            error={editor.isTitleTooLong ? strings.lengthLimit(editor.title.length, MAX_TITLE_LENGTH) : null}
          />
          <TextField
            multiline
            label={strings.text}
            initialValue={editor.text}
            onChangeText={editor.setText}
            error={editor.isTextTooLong ? strings.lengthLimit(editor.text.length, MAX_TEXT_LENGTH) : null}
            style={styles.fill}
          />
        </KeyboardAvoidingView>
      )}
    </SafeAreaView>
  );
}

function confirm(question: string, action: string, onConfirm: () => void) {
  Alert.alert(question, undefined, [
    { text: strings.cancel, style: 'cancel' },
    { text: action, style: 'destructive', onPress: onConfirm },
  ]);
}

const styles = StyleSheet.create({
  fill: { flex: 1 },
  actions: { flexDirection: 'row' },
  fields: { flex: 1, padding: 16, gap: 12 },
});
