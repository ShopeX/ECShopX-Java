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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导购员通知详情行（恒 14 键；**with_log≠0 追加 distributors → 15 键**）。
 * 类型证据 SalespersonNotice 域。distributor_id/all_distributor 为 DB 字符串原样；
 * distributors 三形态：all_distributor=1 → **字符串 all**；显式 ID JSON 数组 → [{name}]（非法 JSON → 422「店铺数据无效」）；否则 []。
 */
@Schema(name = "SalespersonNoticeDetailRow")
public class SalespersonNoticeDetailRowDoc {

	@Schema(description = "通知 ID", example = "3")
	public Long notice_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "标题", example = "上新通知")
	public String title;

	@Schema(description = "内容", example = "新品已上架")
	public String content;

	@Schema(description = "通知类型（缺省 1）", example = "1")
	public Integer notice_type;

	@Schema(description = "已发送次数（缺省 0）", example = "0")
	public Integer sent_times;

	@Schema(description = "删除标记（缺省 0）", example = "0")
	public Integer is_delete;

	@Schema(description = "撤回标记（缺省 0）", example = "0")
	public Integer withdraw;

	@Schema(description = "状态（缺省 1）", example = "1")
	public Integer status;

	@Schema(description = "店铺 ID JSON 数组（**DB 字符串原样** trim；null/空白 → 空串）", example = "[5,6]")
	public String distributor_id;

	@Schema(description = "是否全部门店（**字符串**，缺省 0；1=全部）", example = "0")
	public String all_distributor;

	@Schema(description = "最后发送时间（Unix 秒，缺省 0）", example = "0")
	public Integer last_sent_time;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "null")
	public Integer updated;

	@Schema(description = "【条件键：with_log≠0】店铺形态（all_distributor=1 → 字符串 all；显式 IDs → [{name}]；否则 []）",
			example = "[{\"name\":\"示例门店\"}]")
	public Object distributors;
}
