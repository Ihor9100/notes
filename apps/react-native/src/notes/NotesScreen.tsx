import { Stack, useRouter } from 'expo-router';
import { useEffect } from 'react';
import { Alert, FlatList, Pressable, StyleSheet, Text, View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';

import type { Note } from '@/data/NotesRepository';
import { useRepositories } from '@/data/RepositoriesContext';
import { Button } from '@/ui/Button';
import { Centered, Loading } from '@/ui/Centered';
import { strings } from '@/ui/strings';
import { useColors } from '@/ui/theme';

import { useNotes } from './useNotes';

export function NotesScreen() {
  const router = useRouter();
  const insets = useSafeAreaInsets();
  const { auth, notes } = useRepositories();
  const { state, retry } = useNotes(notes);

  useEffect(() => notes.onWriteError(() => Alert.alert(strings.writeError)), [notes]);

  return (
    <View style={styles.fill}>
      <Stack.Screen
        options={{
          title: strings.notes,
          headerRight: () => <Button label={strings.signOut} onPress={() => auth.signOut()} />,
        }}
      />
      {state.status === 'loading' && <Loading />}
      {state.status === 'error' && (
        <Centered message={strings.notesError}>
          <Button label={strings.retry} onPress={retry} />
        </Centered>
      )}
      {state.status === 'loaded' && state.notes.length === 0 && (
        <Centered message={strings.noNotes} />
      )}
      {state.status === 'loaded' && state.notes.length > 0 && (
        <FlatList
          data={state.notes}
          keyExtractor={(note) => note.id}
          renderItem={({ item }) => (
            <NoteRow
              note={item}
              onPress={() => router.navigate({ pathname: '/note/[id]', params: { id: item.id } })}
            />
          )}
          contentInsetAdjustmentBehavior="automatic"
          // Leaves room to scroll the last note above the add button.
          contentContainerStyle={{ paddingBottom: insets.bottom + 88 }}
        />
      )}
      <Button
        filled
        label={strings.addNote}
        onPress={() => router.navigate('/note/new')}
        style={[styles.add, { bottom: insets.bottom + 16, right: insets.right + 16 }]}
      />
    </View>
  );
}

function NoteRow({ note, onPress }: { note: Note; onPress: () => void }) {
  const colors = useColors();
  const text = note.text.trim();
  return (
    <Pressable
      accessibilityRole="button"
      onPress={onPress}
      style={({ pressed }) => [
        styles.row,
        { borderBottomColor: colors.divider, opacity: pressed ? 0.6 : 1 },
      ]}
    >
      <Text numberOfLines={1} style={[styles.title, { color: colors.text }]}>
        {note.title.trim() || strings.untitled}
      </Text>
      {text ? (
        <Text numberOfLines={2} style={[styles.text, { color: colors.secondaryText }]}>
          {text}
        </Text>
      ) : null}
      <Text style={[styles.date, { color: colors.secondaryText }]}>
        {note.updatedAt.toLocaleString(undefined, { dateStyle: 'medium', timeStyle: 'short' })}
      </Text>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  fill: { flex: 1 },
  add: { position: 'absolute', minHeight: 56, borderRadius: 28 },
  row: { paddingHorizontal: 16, paddingVertical: 12, gap: 2, borderBottomWidth: 1 },
  title: { fontSize: 17, fontWeight: '500' },
  text: { fontSize: 15 },
  date: { fontSize: 13 },
});
