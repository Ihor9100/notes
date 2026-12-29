import { useLocalSearchParams } from 'expo-router';

import { EditorScreen } from '@/editor/EditorScreen';

export default function EditNote() {
  const { id } = useLocalSearchParams<{ id: string }>();
  return <EditorScreen noteId={id} />;
}
