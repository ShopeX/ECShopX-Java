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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；JsSDK 成功 data（wx.config 参数，恒 9 键）。
 * beta/debug 恒 false；jsApiList/openTagList 恒空数组（前端自行填充）；appId=corpid；nonceStr 随机 16 位字母数字；timestamp 当前秒；url 回显；signature=SHA1(jsapi_ticket=...&noncestr=...&timestamp=...&url=...)。
 */
@Schema(name = "WorkWechatJsConfigData")
public class WorkWechatJsConfigDataDoc {

	@Schema(description = "恒 false", example = "false")
	public Boolean beta;

	@Schema(description = "恒 false", example = "false")
	public Boolean debug;

	@Schema(description = "恒空数组（前端自行填充）", example = "[]")
	public java.util.List<Object> jsApiList;

	@Schema(description = "恒空数组（前端自行填充）", example = "[]")
	public java.util.List<Object> openTagList;

	@Schema(description = "企业微信 corpid", example = "ww1234567890abcdef")
	public String appId;

	@Schema(description = "随机 16 位字母数字", example = "aB3xY9kQ2mNpLwRt")
	public String nonceStr;

	@Schema(description = "当前时间秒", example = "1767225600")
	public Long timestamp;

	@Schema(description = "页面 URL 回显（trim 后）", example = "https://h5.example.com/workwechat?company_id=1")
	public String url;

	@Schema(description = "JS-SDK 签名（SHA1 小写 hex）", example = "0f9de62fce790f9a083d5c99e95740ceb90c27ed")
	public String signature;
}
