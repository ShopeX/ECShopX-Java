/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；公众号永久二维码 data。**键集三态**：
 * appid 空白/创建异常（非 Resource）→ {url:"",base64Image:""}（恒 2 空串键）；
 * 正常 is_base64 假 → 仅 {url}；is_base64 真 → {url,base64Image}（下载失败空串；data:image/jpg;base64, 前缀）。
 * url=微信 showqrcode URL（scene=appid 字符串永久二维码）。
 */
@Schema(name = "WechatOffiaccountQrcodeData")
public class WechatOffiaccountQrcodeDataDoc {

	@Schema(description = "二维码图片 URL（异常/未传 appid → 空串）", example = "https://mp.weixin.qq.com/cgi-bin/showqrcode?ticket=TICKET_DEMO")
	public String url;

	@Schema(description = "Base64 图片（**条件键**：is_base64 真或空 payload 才输出；data:image/jpg;base64, 前缀；下载空 → 空串）", example = "data:image/jpg;base64,/9j/4AAQSkZJRg==")
	public String base64Image;
}
