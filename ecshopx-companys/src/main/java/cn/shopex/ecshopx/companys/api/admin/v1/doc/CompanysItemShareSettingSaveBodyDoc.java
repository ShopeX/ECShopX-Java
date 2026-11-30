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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；商品分享设置读写 POST 写分支请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.itemShareSetting}（POST 恒走写分支；query 首个非空白值并入、body 覆盖）→
 * {@code validateItemShareSaveBody}（is_open 必填；is_open=true 时 valid_grade/msg/page 必填）→
 * {@code ItemShareSettingRedisService.save}（**整 merged map 原样 JSON 序列化覆盖写入，无白名单**；
 * 下列 4 键为校验涉及的固定键，其余 query/body 键透传存储，读分支逐键覆盖默认）。
 */
@Schema(
		name = "CompanysItemShareSettingSaveBody",
		description =
				"商品分享设置请求体（POST 恒写入；整 merged map 原样存 Redis ItemShareSetting:{companyId}，"
						+ "任意其余键透传；下列 4 键为校验固定键。is_open 判定为 \"true\" 时才继续校验"
						+ " valid_grade/msg/page；is_open=false 时其余键不校验直接写入）")
public class CompanysItemShareSettingSaveBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "是否开启分享限制（必填：缺失/null →「商品分享是否限制不能为空」）。接受 JSON 布尔 true/false，"
					+ "或 trim 后恰为 \"true\"/\"false\" 的字符串（query 通道即字符串形态）；其余取值 →"
					+ "「商品分享是否限制取值无效」。非 \"true\" 时跳过其余校验直接写入",
			example = "true")
	public Object is_open;

	@Schema(
			description = "可分享会员等级（is_open=true 时必填：须为非空 List/Collection/数组，否则「可分享会员等级至少选择一个」；"
					+ "元素本端点不校验，读分支逐个字符串化。is_open=false 时可不传）",
			example = "[\"1\",\"2\"]")
	public Object valid_grade;

	@Schema(
			description = "分享限制提示语（is_open=true 时必填：null/trim 后空串 →「分享限制提示语不能为空」；"
					+ "trim 后超过 20 字符 →「分享限制提示语不能超过20个字」；非字符串先 String.valueOf 再 trim。"
					+ "is_open=false 时可不传）",
			example = "升级会员后可分享")
	public Object msg;

	@Schema(
			description = "分享跳转页面（is_open=true 时必填：键须存在且非 null；接受非空白字符串/数值/非空 Collection/数组；"
					+ "Map、布尔、空数组、空白字符串及其他类型 →「分享跳转页面不能为空」。结构原样存储，读分支透传。"
					+ "is_open=false 时可不传）",
			example = "[\"index\",\"itemlist\"]")
	public Object page;
}