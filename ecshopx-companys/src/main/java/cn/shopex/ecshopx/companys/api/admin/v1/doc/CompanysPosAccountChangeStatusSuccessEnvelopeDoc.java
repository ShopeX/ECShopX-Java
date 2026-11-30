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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；变更POS账号状态成功信封，对应
 * {@code ApiResult.ok(toPublicRow(row, null))}
 * （{@code PosStoreAccountStatusService.change}:41-48）：
 * data 恒 12 键公开字段（与详情同组件，不含密码）；**shop 参数恒 null →
 * shop_code/shop_name 恒空串**（本端点不回填门店名）；updated 为服务端当前秒。
 * 同状态动作幂等（仍更新 updated）。副作用：pos_store_account 行 status/updated 更新。
 */
@Schema(name = "CompanysPosAccountChangeStatusSuccessEnvelope")
public class CompanysPosAccountChangeStatusSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "变更后账号回显（恒 12 键；shop_code/shop_name 恒空串，不回填门店）")
	public CompanysPosAccountDetailSuccessEnvelopeDoc.CompanysPosAccountDetailDataDoc data;
}