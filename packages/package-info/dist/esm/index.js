import { registerPlugin } from '@capacitor/core';
// No web implementation: in a browser each method rejects with UNIMPLEMENTED
const PackageInfo = registerPlugin('PackageInfo');
export * from './definitions';
export { PackageInfo };
//# sourceMappingURL=index.js.map