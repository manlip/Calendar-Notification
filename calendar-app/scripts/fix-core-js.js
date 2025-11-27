const fs = require('fs');
const path = require('path');

const coreJsPath = path.join(__dirname, '..', 'node_modules', 'core-js-pure');
const featuresPath = path.join(coreJsPath, 'features');

// Create features directory if it doesn't exist
if (!fs.existsSync(featuresPath)) {
  fs.mkdirSync(featuresPath, { recursive: true });
}

// Create global-this.js shim
const shimContent = `// Polyfill shim for globalThis - compatible with older code expecting features/global-this
'use strict';
module.exports = typeof globalThis !== 'undefined' ? globalThis : 
                 typeof self !== 'undefined' ? self : 
                 typeof window !== 'undefined' ? window : 
                 typeof global !== 'undefined' ? global : 
                 Function('return this')();
`;

fs.writeFileSync(path.join(featuresPath, 'global-this.js'), shimContent);
console.log('Created core-js-pure/features/global-this.js shim');

