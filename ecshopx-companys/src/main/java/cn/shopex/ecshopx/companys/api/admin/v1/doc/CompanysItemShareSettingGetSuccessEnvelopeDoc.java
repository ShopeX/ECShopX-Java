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
 * 仅 OpenAPI 文档；商品分享设置读写 GET 分支成功信封，对应
 * {@code ApiResult.ok(ItemShareSettingRedisService.getEffective(companyId))}（ItemShareSettingView DTO）：
 * data 恒 4 键；Redis ItemShareSetting:{companyId} 对象逐键覆盖默认（解析失败保留默认）。
 */
@Schema(name = "CompanysItemShareSettingGetSuccessEnvelope")
public class CompanysItemShareSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "商品分享设置（恒 4 键）")
	public CompanysItemShareSettingGetDataDoc data;

	@Schema(name = "CompanysItemShareSettingGetData")
	public static class CompanysItemShareSettingGetDataDoc {

		@Schema(
				description = "是否开启分享限制（**反向判定**：存储文本化值非 \"false\" 即 true——缺省 \"false\"→false，"
						+ "\"0\"/\"true\"/其他文本均 true）",
				example = "false")
		public Boolean is_open;

		@Schema(
				description = "可分享会员等级（存储数组元素逐个字符串化，null 元素归空串；非数组/缺省 []）",
				example = "[\"1\",\"2\"]")
		public Object valid_grade;

		@Schema(description = "分享限制提示语（缺省空串；null 归空串）", example = "升级会员后可分享")
		public String msg;

		@Schema(
				description = "分享跳转页面（存储 JSON 节点转 Java 结构透传：数组/字符串/数值等；缺省/null []）",
				example = "[\"index\",\"itemlist\"]")
		public Object page;
	}
}