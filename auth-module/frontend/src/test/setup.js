import '@testing-library/jest-dom/vitest'
import { afterEach } from 'vitest'
import { cleanup } from '@testing-library/react'

// Retire les composants affichés entre deux tests.
afterEach(() => cleanup())
