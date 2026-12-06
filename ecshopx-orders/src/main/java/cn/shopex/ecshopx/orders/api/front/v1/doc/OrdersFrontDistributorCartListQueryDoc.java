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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 分销商购物车查询参数（GET 双通道：OAS 3.0 不输出 GET requestBody，
 * body 键按等价 query 表达；同名键 body 覆盖 query）。
 * 证据：CartController.getDistributorCartList（normalizeDistributorCartListQuery/normalizeDistributorCartItemsList）
 * → WxappH5DistributorCartListService（buildCartListWrapper/resolveShopIdFilter/buildInputData）。
 * company_id/user_id 取自 JWT claims 或匿名公司解析（appid/authorizer-appid header → 固定租户 → query company_id → Origin 域名）；
 * user_id falsy 且非 offline → data=[]。
 */
@Schema(name = "OrdersFrontDistributorCartListQuery", description = "分销商购物车查询参数（query 与 GET body 等价，body 优先）")
public class OrdersFrontDistributorCartListQueryDoc {

	@Schema(description = "店铺 ID（缺省回退 distributor_id；null/false/0/空白/\"undefined\"/非数字 → 0；>0 或 isShopScreen=1 时精确过滤 shop_id）", example = "9")
	public Object shop_id;

	@Schema(description = "店铺 ID 回退键（仅 shop_id 未设时读取）", example = "9")
	public Object distributor_id;

	@Schema(description = "店铺类型（缺省 distributor；行组装同 GET /cart：distributor/drug/pointsmall，其他 → 嵌入 422）", example = "distributor")
	public String shop_type;

	@Schema(description = "购物车类型（缺省 cart；offline=离线商品直算（读 items，不查 DB，匿名可用）；fastbuy=Redis 立即购买行；其他值透传列表层按 cart 查询）", example = "cart")
	public String cart_type;

	@Schema(description = "跨境标记（缺省 0；非数字 → 0；=1 时行加 iscrossborder=1）", example = "0")
	public Integer iscrossborder;

	@Schema(description = "大屏标记（缺省 0；非数字 → 0；=1 时强制按 shop_id 精确过滤）", example = "0")
	public Integer isShopScreen;

	@Schema(description = "无店铺过滤（**缺省 2**；非数字 → 0；=1 且未指定店铺/大屏时仅查 shop_id=0 平台行；2=全部）", example = "2")
	public Integer isNostores;

	@Schema(description = "设备标记（透传列表层 userDevice；pc 时跳过限时特惠/加价购挂载与 package 子品价）", example = "h5")
	public String user_device;

	@Schema(description = "离线商品数组（**仅 cart_type=offline**；元素 Map，非 Map 元素跳过并告警；空 → data 仅 2 键）")
	public List<OrdersFrontDistributorCartOfflineItemDoc> items;

	@Schema(name = "OrdersFrontDistributorCartOfflineItem", description = "离线商品行（buildOfflineCartsFromItems 读取 4 键）")
	public static class OrdersFrontDistributorCartOfflineItemDoc {

		@Schema(description = "SKU ID（宽松 Long；≤0 跳过该行）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
		public Object item_id;

		@Schema(description = "数量（宽松 Int；≤0 → 1）", example = "2")
		public Object num;

		@Schema(description = "店铺 ID（宽松 Long；≤0 → 外层 shop_id）", example = "9")
		public Object shop_id;

		@Schema(description = "是否勾选（缺省 true；0/\"false\" → false）", example = "true")
		public Object is_checked;
	}
}