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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；团长申请提交成功 data（恒 9 键；**extra_data 为嵌套对象**〔key_name → {label,value,type}〕，与 GET 端点的 JSON 字符串形态不同；无 created_at/updated_at；refuse_reason 恒 null）。
 * 副作用：INSERT community_chief_apply_info（approve_status=0，created/updated=now）。
 */
@Schema(name = "CommunityApplySubmitData")
public class CommunityApplySubmitDataDoc {

	@Schema(description = "申请 id", example = "1")
	public Long apply_id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "店铺 id", example = "0")
	public Integer distributor_id;

	@Schema(description = "用户 id", example = "1001")
	public Long user_id;

	@Schema(description = "团长名（trim；缺失 → null）", nullable = true, example = "张三")
	public String chief_name;

	@Schema(description = "手机号（JWT 解析）", example = "13800138000")
	public String chief_mobile;

	@Schema(description = "附加字段嵌套对象（动态 key_name → 单元；见 CommunityApplySubmitExtraCell；样例键 wechat_no）", example = "{\"wechat_no\":{\"label\":\"微信号\",\"value\":\"wx_zhangsan\",\"type\":1}}")
	public java.util.Map<String, CommunityApplySubmitExtraCellDoc> extra_data;

	@Schema(description = "审批状态（恒 0）", example = "0")
	public Integer approve_status;

	@Schema(description = "驳回原因（恒 null）", nullable = true)
	public String refuse_reason;
}
