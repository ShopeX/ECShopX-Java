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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；保存基础设置请求体（{@code MerchantSettingController.collectSaveBaseParams}，
 * 白名单 SAVE_BASE_PARAM_KEYS 恒 4 键，**均必填**，校验在 {@code MerchantBaseSettingSaveService.validate:136-155}）。
 * 双通道：query/form 同名参数（含 key[] 数组变体）与 application/json body 等价，JSON body 覆盖同名值（显式 null 也覆盖）。
 * 注意：本方法 JSON 解析**无**对象校验/异常包装（readValue 直转 Map）——非对象/非法 JSON → HttpMessageNotReadableException →
 * **真实 HTTP 400 标准 ApiResult「请求体格式错误」**（GlobalExceptionHandler.handleNotReadable），与更新商户端点不同。
 */
@Schema(name = "MerchantBaseSettingSaveBody")
public class MerchantBaseSettingSaveBodyDoc {

	@Schema(
			description =
					"是否允许加盟商入驻（**必填**：null/空白字符串 → 422「是否允许加盟商入驻必填」；"
							+ "宽松布尔归一：true/1/\"1\"/\"true\" → 存 \"true\"，其余（false/0/\"0\"/\"false\"/任意串）→ 存 \"false\"。"
							+ "证据：MerchantBaseSettingSaveService.isStatusLooseTrue:180-202）",
			example = "true")
	public Object status;

	@Schema(
			description =
					"是否在 PC 端展示入口（**必填，仅字符串** \"true\"/\"false\"（忽略大小写、trim）；"
							+ "null/布尔类型/空白/其他值 → 422「是否在pc端展示入口」；JSON 传布尔 true 也会失败，须传字符串。"
							+ "证据：validateDisplayOnPc:161-178）",
			example = "true")
	public String display_on_pc;

	@Schema(
			description =
					"允许加盟商入驻类型（**必填**：null/空白字符串/空数组 → 422「允许加盟商入驻类型必填」；"
							+ "元素取值 enterprise 企业 / soletrader 个体工商户（本端点不校验元素枚举，原样存储）；"
							+ "form 通道 settled_type[] 多值或 JSON 数组）",
			example = "[\"enterprise\",\"soletrader\"]")
	public List<String> settled_type;

	@Schema(
			description = "入驻协议内容（**必填**：null/空白字符串 → 422「入驻协议内容必填」；可为富文本，原样存储）",
			example = "欢迎入驻本协议…")
	public String content;
}