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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取安装协议成功信封（**标准 ApiResult**，UpgradeController.getAgreement）。
 * **data 双形态**：usercenter 响应 data.agreement 节点原样透传（8 键对象）；
 * 远端 body 空/非 JSON/root 非对象/data 非对象/agreement 缺失或 null → **空数组 []**
 * （{@code UpgradeAgreementQueryService.getAgreement}）。
 * agreement 内部字段证据：代码为远端透传（不读内部键），字段集来自用户实测 usercenter 响应样例（2026-12-01）：
 * agreement_id/agreement_type 数字；content 为 HTML 实体编码文本（&lt;p&gt; 形态，非裸 HTML，实测约 33600 字符，
 * 前端 unescape 后渲染）；intro/name/version/created_at/updated_at 字符串（日期时间为 "yyyy-MM-dd HH:mm:ss" 串，非 epoch；
 * version 为协议版本串，与 detect_version 的包版本无关）。
 * 本端点匿名公开（无 @AdminAuth/@Activated，JWT Filter 显式豁免），专属 IP 限流 30 次/分钟。
 */
@Schema(name = "EspierSystemAgreementSuccessEnvelope")
public class EspierSystemAgreementSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "安装协议（usercenter data.agreement 透传，8 键对象；远端缺失/解析失败 → 空数组 []）",
			oneOf = {
				EspierSystemAgreementRowDoc.class,
				EspierSystemAgreementEmptyDoc.class
			})
	public Object data;

	/** 远端 agreement 缺失/响应不可解析时 service 返回 Collections.emptyList()，data 为 []。 */
	@Schema(name = "EspierSystemAgreementEmpty", type = "array", description = "空数组 []（远端 body 空/非 JSON/data 非对象/agreement 缺失或 null）")
	public static class EspierSystemAgreementEmptyDoc {
	}

	@Schema(name = "EspierSystemAgreementRow")
	public static class EspierSystemAgreementRowDoc {

		@Schema(description = "协议 ID（管理端登录、商派账号绑定会原样回传）", example = "105")
		public Long agreement_id;

		@Schema(description = "协议类型（数字；本地无枚举说明）", example = "1")
		public Integer agreement_type;

		@Schema(
				description = "协议正文（**HTML 实体编码文本**，如 &lt;p&gt; 形态，非裸 HTML；实测约 33600 字符，前端 unescape 后渲染；example 为截断示意）",
				example = "&lt;p class=&quot;MsoNormal&quot;&gt;……&lt;/p&gt;")
		public String content;

		@Schema(description = "协议简介", example = "软件产品协议")
		public String intro;

		@Schema(description = "协议名称", example = "软件产品协议")
		public String name;

		@Schema(description = "协议版本串（非 detect_version 的包版本）", example = "20220410220432")
		public String version;

		@Schema(description = "创建时间（日期时间字符串 yyyy-MM-dd HH:mm:ss，非 epoch）", example = "2022-03-23 14:48:48")
		public String created_at;

		@Schema(description = "更新时间（日期时间字符串 yyyy-MM-dd HH:mm:ss，非 epoch）", example = "2022-04-10 22:04:32")
		public String updated_at;
	}
}