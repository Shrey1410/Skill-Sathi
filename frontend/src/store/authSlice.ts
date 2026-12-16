import { createSlice, type PayloadAction } from '@reduxjs/toolkit'

export interface SessionUser {
  id: number
  username: string
  email: string
}

interface AuthState {
  user: SessionUser | null
}

const initialState: AuthState = {
  user: null,
}

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    setSession(state, action: PayloadAction<SessionUser>) {
      state.user = action.payload
    },
    clearSession(state) {
      state.user = null
    },
  },
})

export const { setSession, clearSession } = authSlice.actions
export default authSlice.reducer
