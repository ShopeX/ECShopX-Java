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

package cn.shopex.ecshopx.wsugc.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；标签详情成功信封（**标准 ApiResult**，wsugc front
 * TagController.getTagDetail → TagDetailService.buildH5TagDetailResponse）。
 *
 * <p>data 恒 1 键 tag_info：**查无 → null**；命中 → **16 键基础 + 展示派生**（键按字母序）。
 *
 * <p>tag_id 解析：缺省/空白 → 查 tag_id IS NULL；数字 → 精确；**非数字 → 查 tag_id=-1**（通常查无）。
 *
 * <p>派生：created>0 时追加 **created_text 与 updated_text（同值）**；
 * **manual_verify_time>0 时被替换为 yyyy-MM-dd HH:mm:ss 文本**；status_text；
 * user_id≠0 时追加 userInfo（H5 白名单 username/avatar/headimgurl/nickname/user_id，**不含 mobile**）；
 * **user_id 为 0/null 时移除 mobile 键**；
 * **ai_verify_time：null 保持 null、0 → 字符串 "0"、其它保持数值**。
 *
 * <p>副作用：无（只读 SELECT + 会员资料）。
 */
@Schema(
		name = "WsugcFrontTagDetailSuccessEnvelope",
		description = "标签详情成功信封（标准 ApiResult；data.tag_info 为对象或 null）")
public class WsugcFrontTagDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "详情包装（恒 1 键）")
	public WsugcFrontTagDetailDataDoc data;

	@Schema(name = "WsugcFrontTagDetailData", description = "详情包装（tag_info）")
	public static class WsugcFrontTagDetailDataDoc {

		@Schema(description = "标签详情（查无 → null）", nullable = true)
		public WsugcFrontTagDetailInfoDoc tag_info;
	}

	@Schema(name = "WsugcFrontTagDetailInfo", description = "标签详情（16 基础键 + 派生/条件键；键按字母序）")
	public static class WsugcFrontTagDetailInfoDoc {

		@Schema(description = "标签 ID", example = "5")
		public Long tag_id;

		@Schema(description = "标签名称", example = "穿搭")
		public String tag_name;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "排序", example = "0")
		public Integer p_order;

		@Schema(description = "创建人会员 ID（**输出 int**；null → 0）", example = "102")
		public Integer user_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "是否启用", example = "1")
		public Integer enabled;

		@Schema(description = "审核状态（0/1/2/3/4）", example = "1")
		public Integer status;

		@Schema(description = "经手人 ID", example = "0")
		public Long operator_id;

		@Schema(description = "来源", example = "1")
		public Integer source;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Integer updated;

		@Schema(
				description = "机器审核时间（**null 保持 null；0 → 字符串 \"0\"；其它为数值**）",
				example = "0",
				nullable = true)
		public Object ai_verify_time;

		@Schema(
				description = "人工审核时间（**>0 时为 yyyy-MM-dd HH:mm:ss 文本**；否则数值 0）",
				example = "0")
		public Object manual_verify_time;

		@Schema(description = "人工拒绝原因（可 null）", example = "", nullable = true)
		public String manual_refuse_reason;

		@Schema(description = "机器拒绝原因（可 null）", example = "", nullable = true)
		public String ai_refuse_reason;

		@Schema(description = "**条件键**：手机号（**user_id 为 0/null 时被移除**）", example = "13800000000")
		public String mobile;

		@Schema(description = "**条件键**：创建时间文本 yyyy-MM-dd HH:mm:ss（created>0 才有）", example = "2026-12-07 20:00:00")
		public String created_text;

		@Schema(description = "**条件键**：更新时间文本（**与 created_text 同值**）", example = "2026-12-07 20:00:00")
		public String updated_text;

		@Schema(
				description = "状态文案（0 待审核 / 1 审核通过 / 2 机器拒绝 / 3 待人工审核 / 4 人工拒绝；其它空串）",
				example = "审核通过")
		public String status_text;

		@Schema(
				description = "**条件键（user_id≠0）**：创建人资料（H5 白名单 username/avatar/headimgurl/nickname/user_id 中存在的键）",
				example = "{\"nickname\":\"张三\",\"user_id\":102}")
		public Map<String, Object> userInfo;
	}
}
