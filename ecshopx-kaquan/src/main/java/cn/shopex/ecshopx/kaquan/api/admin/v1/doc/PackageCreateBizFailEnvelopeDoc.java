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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；创建卡券包业务失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code CardPackageCreateService} ResourceException——请选择小于20张优惠券（内容＞20 项）/ 优惠券信息不存在（本公司查无）/
 * {券标题}发送数量不能大于领券限制（give_num＞get_limit）/ 数据创建失败，请稍后重试（插入后无有效 package_id）；
 * 经 {@code GlobalExceptionHandler} 类级 @DingoResponse(resource=DINGO) → {"data":{message,status_code:422}}（无嵌入码缺省 422，无 errors 键；事务回滚）。
 */
@Schema(
		name = "PackageCreateBizFailEnvelope",
		description = "业务失败包装信封（HTTP 200，data.status_code=422；全局 Dingo resource=DINGO）")
public class PackageCreateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PackageCreateBizFailDataDoc data;

	@Schema(name = "PackageCreateBizFailData")
	public static class PackageCreateBizFailDataDoc {

		@Schema(
				description = "错误文案：请选择小于20张优惠券 / 优惠券信息不存在 / {券标题}发送数量不能大于领券限制 / 数据创建失败，请稍后重试",
				example = "优惠券信息不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}