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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；社区团设置查询/保存成功信封，对应
 * {@code CommunitySettingService.getSetting}：固定 5 默认键 + Redis JSON 存储值覆盖
 * （保存接口整包透传写入，未保存过的额外键不会出现；已保存的额外键原样返回，键名运行时决定）。
 */
@Schema(name = "CommunitySettingSuccessEnvelope")
public class CommunitySettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description =
					"设置对象（固定 5 键兜底 + 已保存值覆盖；保存接口写入的其余键会原样透传返回，"
							+ "键名由保存请求决定，无固定清单）")
	public CommunitySettingDataDoc data;

	@Schema(name = "CommunitySettingData")
	public static class CommunitySettingDataDoc {

		@Schema(
				description = "成团条件类型：num 按数量 / money 按金额（默认 \"num\"；保存时必填且仅这两值）",
				example = "num")
		public String condition_type;

		@Schema(
				description =
						"最低成团金额（元；默认 0；condition_type=money 时成团校验按 ≥0 数值解析并 ×100 比分；"
								+ "已保存值可能为数字或字符串，原样返回）",
				example = "0")
		public Object condition_money;

		@Schema(
				description = "团长协议内容（默认空串；键名即为 aggrement——源码拼写；前端团长接口透出）",
				example = "")
		public String aggrement;

		@Schema(description = "社区团说明（默认空串；前端团长接口透出）", example = "")
		public String explanation;

		@Schema(
				description = "佣金比例（默认 0；保存时若出现须为 0–100 数值；已保存值可能为数字或字符串，原样返回）",
				example = "0")
		public Object rebate_ratio;
	}
}