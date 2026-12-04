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
 * 仅 OpenAPI 文档；上传小程序码 base64 data（恒 1 键 base64Image，data:image/jpg;base64, 前缀）。
 * 微信 getwxacodeunlimit（env_version=release，auto_color=true）生成小程序码图片转 Base64。
 */
@Schema(name = "WechatWxaCodeunlimitData")
public class WechatWxaCodeunlimitDataDoc {

	@Schema(description = "小程序码 Base64（data:image/jpg;base64, 前缀）", example = "data:image/jpg;base64,/9j/4AAQSkZJRg==")
	public String base64Image;
}
