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
 * 仅 OpenAPI 文档；上传隐私指引文件成功 data（微信 OPEN_UPLOAD_PRIVACY_FILE 响应 JSON 对象整体透传；非对象 → 422「微信接口请求失败」）。
 * 固定可证键：errcode/errmsg（微信接口族信封键，证据：WxaSetPrivacySettingService 读取同族隐私接口响应）。其余键微信定义原样透传；本端点不校验 errcode 非 0。
 */
@Schema(name = "WechatWxaPrivacyExtFileData")
public class WechatWxaPrivacyExtFileDataDoc {

	@Schema(description = "微信业务码（透传，0 成功；本端点不校验非 0）", example = "0")
	public Integer errcode;

	@Schema(description = "微信提示文案（透传）", example = "ok")
	public String errmsg;
}
