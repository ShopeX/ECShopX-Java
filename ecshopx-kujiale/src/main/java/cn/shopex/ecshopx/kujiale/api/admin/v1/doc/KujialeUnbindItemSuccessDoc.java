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

package cn.shopex.ecshopx.kujiale.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；解绑设计师作品与商品成功响应（**裸 Map 外层 {data:inner}，无 ApiResult code/msg 包装**，
 * KuController.unbindDesignerWorksItem:260-261 {@code Map.of("data", inner)}）。
 * inner 固定 5 键 success/message/total/success_count/fail_count + 可选 errors（仅行级失败非空时存在）。
 * 证据：{@code KujialeDesignerWorksUnbindItemService.unbind}（:104-113）：success 恒 true（行级失败不影响）；
 * message 固定「批量解绑完成」；total=归一化行数；逐行删除 kujiale_designer_works_item_rel（ECX-10894：商品查无/公司为空/外租户 →
 * 行级错误「绑定关系不存在」且不删除）。副作用：逐行 DELETE（方法无事务注解）；类级 @ShopLog 写操作员日志。
 */
@Schema(name = "KujialeUnbindItemSuccess", description = "解绑成功（外层 {data:inner}；inner 5 固定键 + 可选 errors）")
public class KujialeUnbindItemSuccessDoc {

	@Schema(description = "解绑结果（固定 5 键 + 可选 errors）")
	public KujialeUnbindItemInnerDoc data;

	@Schema(name = "KujialeUnbindItemInner")
	public static class KujialeUnbindItemInnerDoc {

		@Schema(description = "是否成功（恒 true；行级失败仅计 fail_count/errors，HTTP 仍 200）", example = "true")
		public Boolean success;

		@Schema(description = "提示文案，固定「批量解绑完成」（部分/全部行失败不变）", example = "批量解绑完成")
		public String message;

		@Schema(description = "归一化后的总行数（空数组 [] 视为 1 行）", example = "2")
		public Integer total;

		@Schema(description = "成功解绑行数", example = "1")
		public Integer success_count;

		@Schema(description = "失败行数（缺少键/格式错误/绑定不存在/外租户）", example = "1")
		public Integer fail_count;

		@Schema(
				description = "行级错误文案数组（仅 fail_count>0 时存在；如「第n条数据缺少 design_id 或 item_id」/「第n条数据的 item_id 格式错误」/"
						+ "「第n条数据的 design_id 不能为空」/「第n条数据的绑定关系不存在」）")
		public List<String> errors;
	}
}