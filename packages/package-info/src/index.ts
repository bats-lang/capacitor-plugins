import { registerPlugin } from '@capacitor/core';

import type { PackageInfoPlugin } from './definitions';

// No web implementation: in a browser each method rejects with UNIMPLEMENTED
const PackageInfo = registerPlugin<PackageInfoPlugin>('PackageInfo');

export * from './definitions';
export { PackageInfo };
