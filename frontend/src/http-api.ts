import axios, { AxiosResponse, AxiosError } from 'axios';
import { ImageType } from '@/image';
import { UserType } from './user';
import { userInfo } from 'os';

const instance = axios.create({
  baseURL: "/",
  timeout: 15000,
});

const responseBody = (response: AxiosResponse) => response.data;

const requests = {
  get: (url: string, param: {}) => instance.get(url, param).then(responseBody),
  post: (url: string, body: {}) => instance.post(url, body, { headers: { "Content-Type": "multipart/form-data" }, }).then(responseBody),
  put: (url: string, body: {}) => instance.put(url, body).then(responseBody),
  delete: (url: string) => instance.delete(url).then(responseBody),
}

export const api = {
  getImageList: (): Promise<ImageType[]> => requests.get('images', {}),
  getUserImageList: (user: String): Promise<ImageType[]> => requests.get(`images/user/${user}`, {}),
  getImage: (id: number, token: string): Promise<Blob> => requests.get(`images/${id}?token=${token}`, { responseType: "blob" }),
  createImage: (form: FormData): Promise<string> => requests.post('images', form),// Le token de session est dans le formulaire
  deleteImage: (id: number, token: string): Promise<void> => requests.delete(`images/${id}?token=${token}`).then(() => { }),
  getSimilar: (id: number, n: number, descr: string): Promise<ImageType[]> =>
    requests.get(`images/${id}/similar?n=${n}&descr=${descr}`, {}),
  getMetadata: (id: number): Promise<ImageType[]> => requests.get(`images/${id}/metadata`, {}),
  login: (username: String, password: String): Promise<String> => requests.post('login', { username: username, password: password }),
  register: (username: String, password: String): Promise<String> => requests.post('register', { username: username, password: password }),
  checkToken: (token: String): Promise<String> => requests.get(`checktoken?token=${token}`, {}),
  getUserInfos: (user: String): Promise<UserType> =>
    requests.get(`userinfos/${user}`, {}),
  unlockImage: (id: number, token: string): Promise<Blob> => requests.get(`unlock/${id}?token=${token}`, { responseType: "blob" }),
  getUserList: (): Promise<UserType[]> => requests.get('userinfos', {}),
  setWatermark: (user: String, watermark: String, token: string): Promise<String> => requests.post(`setwatermark/${user}?watermark=${watermark}&token=${token}`, {}),
  deleteAccount: (token: string): Promise<void> => requests.post('delete', { token: token }),
};