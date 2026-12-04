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
 * 仅 OpenAPI 文档；通知模板获取成功 data（多态：无行 → 空数组 []；命中 → 恒 9 键行）。
 * **template_id 与 templateId 同值重复键（Doctrine 风格兼容，代码原样）**。
 * content：DB json_array 列 → 空白/null → null；字符串 JSON 解码为对象/数组（非法 → 422「通知模板内容数据异常」）。
 */
@Schema(name = "WorkWechatMsgTemplateGetData")
public class WorkWechatMsgTemplateGetDataDoc {

	@Schema(description = "自增 id", example = "1")
	public Long id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "模板类型 key（waitingDeliveryNotice/salespersonTaskNotice/completeTaskNotice）", example = "waitingDeliveryNotice")
	public String template_id;

	@Schema(description = "模板类型 key（与 template_id 同值重复键，代码原样）", example = "waitingDeliveryNotice")
	public String templateId;

	@Schema(description = "是否关闭（true=关闭）", example = "false")
	public Boolean disabled;

	@Schema(description = "是否放大第一项", example = "false")
	public Boolean emphasis_first_item;

	@Schema(description = "模板标题", example = "待发货通知")
	public String title;

	@Schema(description = "模板内容描述", example = "您有新的待发货订单")
	public String description;

	@Schema(description = "通知主体消息（JSON 解码后的对象/数组；空白 → null；键随模板内容）", example = "[{\"keyname\":\"订单编号\",\"value\":\"202612040001\"}]")
	public Object content;
}
