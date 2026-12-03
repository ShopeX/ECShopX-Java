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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；订单列表 association 行（order_type 缺省路径，AdminOrderListQueryExecutor.associationToRow:668-688，
 * 恒 17 键；distributor_id = assoc.shop_id）。postProcessor 通用路径追加 promoter_user_id/source_name/username/data_masking 条件键
 * （**不追加** salesman_info/distributor_info/items 富化）。类型证据 OrderAssociations 域。
 */
@Schema(name = "OrdersListAssociationRow", description = "关联表订单行（恒 17 键 + 通用 post 条件键）")
public class OrdersListAssociationRowDoc {

	@Schema(description = "订单号（**字符串**）", example = "202311010001")
	public String order_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "订单标题", example = "示例商品")
	public String title;

	@Schema(description = "用户 ID", example = "1")
	public Long user_id;

	@Schema(description = "手机号（遮罩时脱敏）", example = "13800000000")
	public String mobile;

	@Schema(description = "订单类型", example = "normal")
	public String order_type;

	@Schema(description = "订单种类", example = "normal")
	public String order_class;

	@Schema(description = "订单状态", example = "PAYED")
	public String order_status;

	@Schema(description = "门店 ID", example = "0")
	public Long shop_id;

	@Schema(description = "分销商 ID（= assoc.shop_id）", example = "0")
	public Long distributor_id;

	@Schema(description = "来源 ID", example = "0")
	public Long source_id;

	@Schema(description = "监控页面 ID", example = "0")
	public Long monitor_id;

	@Schema(description = "推广员用户 ID", example = "0")
	public Long promoter_user_id;

	@Schema(description = "订单金额（分，Long）", example = "90")
	public Long total_fee;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "导购员 ID", example = "0")
	public Long salesman_id;

	@Schema(description = "商品行（association 路径恒 []）", example = "[]")
	public List<Object> items;

	@Schema(description = "来源名称（条件键：source_id>0 且查得）", example = "示例来源")
	public String source_name;

	@Schema(description = "会员用户名（条件键：user_id>0 且联系人查得；遮罩时脱敏）", example = "user1")
	public String username;

	@Schema(description = "DataPass 遮罩标记（条件键：datapass_block≠0 时恒 true）", example = "true")
	public Boolean data_masking;
}