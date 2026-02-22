import request from '@/utils/request'
import type { AxiosPromise } from 'axios'

interface LoginParams {
  username: string
  password: string
}

interface LoginResponse {
  accessToken: string
  refreshToken: string
  expiresIn: number
}

export function login(data: LoginParams): AxiosPromise<LoginResponse> {
  return request({
    url: '/v1/auth/login',
    method: 'post',
    data
  })
}

export function logout() {
  return request({
    url: '/v1/auth/logout',
    method: 'post'
  })
}

export function getUserInfo() {
  return request({
    url: '/v1/auth/userinfo',
    method: 'get'
  })
}

export function refreshToken(refreshToken: string) {
  return request({
    url: '/v1/auth/refresh',
    method: 'post',
    data: { refreshToken }
  })
}
