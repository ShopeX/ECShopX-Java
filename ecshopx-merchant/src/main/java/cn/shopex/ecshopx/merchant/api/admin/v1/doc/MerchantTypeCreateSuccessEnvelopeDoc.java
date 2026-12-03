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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；新增商户类型成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("status", true))}，
 * MerchantTypeCreateService.insertTopLevel:179 / insertUnderParent:234）。data 恒 1 键 status（布尔，固定 true）。
 * 服务（@Transactional rollbackFor=Exception）：同公司同父级重名 → 422「名称已存在」；
 * parent_id=0 → INSERT level=1；parent_id>0 → 父级公司范围查无 → 422「父级数据错误，请检查后重新提交」、父级 level≥2 → 422「只能添加到二级」，
 * 新 level=2（父顶级）或父 level+1；INSERT 未返回主键 → 422「创建失败」；多语言写入（Accept-Language 生效）；
 * UPDATE path（顶级=新 ID；子级=父 path+","+新 ID）0 行 → 422「未查询到更新数据」；通用异常包装 → 422「创建商户类型失败」。
 * 副作用：INSERT merchant_type + 多语言写入 + UPDATE path；**无操作日志**。
 * @Activated(routeAlias="merchant.type.create")。
 */
@Schema(name = "MerchantTypeCreateSuccessEnvelope")
public class MerchantTypeCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "创建结果（恒 1 键）")
	public MerchantTypeCreateDataDoc data;

	@Schema(name = "MerchantTypeCreateData")
	public static class MerchantTypeCreateDataDoc {

		@Schema(description = "固定布尔 true", example = "true")
		public Boolean status;
	}
}