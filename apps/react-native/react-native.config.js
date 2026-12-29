// Expo Router installs these for navigators that this app does not use, such as the drawer.
// Leaving out their native code makes the app smaller and the builds faster.
const unused = { platforms: { android: null, ios: null } };

module.exports = {
  dependencies: {
    'react-native-gesture-handler': unused,
    'react-native-reanimated': unused,
    'react-native-worklets': unused,
  },
};
