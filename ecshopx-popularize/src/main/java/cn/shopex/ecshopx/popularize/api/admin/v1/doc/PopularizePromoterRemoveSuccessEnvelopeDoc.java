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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；调整推广员上下级关系成功信封（**标准 ApiResult**，PromoterController.updatePromoterRemove）。
 * data 恒 1 键 status（Boolean true）。
 * 副作用（PromoterRelRemoveService @Transactional）：
 * 换绑（new_user_id>0）：UPDATE pid=新上级记录 id、pmobile=新上级存储手机号、pname=新上级 promoter_name（null→空串）
 * WHERE user_id（不带 company 条件）；随后异步等级升级 Job 入队（新上级/本会员/旧 pid>0）。
 * 顶级化（new_user_id≤0）：UPDATE pid/pmobile/pname=NULL（幂等，不因已是顶级拒绝）；入队本会员/旧 pid>0。
 * @ShopLog 非 GET 操作员日志（尽力而为）。@Activated(routeAlias="popularize.promoter.remove")。
 */
@Schema(name = "PopularizePromoterRemoveSuccessEnvelope")
public class PopularizePromoterRemoveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PopularizePromoterRemoveDataDoc data;

	@Schema(name = "PopularizePromoterRemoveData")
	public static class PopularizePromoterRemoveDataDoc {

		@Schema(description = "调整成功，恒 true", example = "true")
		public Boolean status;
	}
}