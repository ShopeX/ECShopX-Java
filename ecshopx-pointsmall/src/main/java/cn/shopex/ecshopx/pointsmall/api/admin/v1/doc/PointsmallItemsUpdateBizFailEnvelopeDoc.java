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

package cn.shopex.ecshopx.pointsmall.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新商品业务失败信封（HTTP 仍 200）：
 * BadRequest → 控制器局部 @ExceptionHandler；Resource → GlobalExceptionHandler DINGO（嵌入缺省 422）。
 * message：请确认您所编辑的商品是否存在（path item_id 校验）/ 核销类型参数不正确 / 商品名称必填 / 请上传商品图片 /
 * 排序值必须为整数 / 商品类型无效 / 更新的商品无效（查无/非本公司/SKU UPDATE 0 行）/ 商品组ID格式错误 /
 * 图片数据格式错误 / 请填写规格商品数据 / 规格商品数据格式错误 / 规格图片数据格式错误 / 创建商品失败 /
 * 药品校验文案 / 服务层异常原文。
 */
@Schema(
		name = "PointsmallItemsUpdateBizFailEnvelope",
		description = "业务失败（HTTP 200，data.status_code=422）")
public class PointsmallItemsUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PointsmallItemsUpdateBizFailDataDoc data;

	@Schema(name = "PointsmallItemsUpdateBizFailData")
	public static class PointsmallItemsUpdateBizFailDataDoc {

		@Schema(description =
				"错误文案：请确认您所编辑的商品是否存在 / 核销类型参数不正确 / 商品名称必填 / 请上传商品图片 / 排序值必须为整数 /"
						+ " 商品类型无效 / 更新的商品无效 / 商品组ID格式错误 / 图片数据格式错误 / 请填写规格商品数据 /"
						+ " 规格商品数据格式错误 / 创建商品失败 / 药品校验文案 / 服务层异常原文",
				example = "更新的商品无效")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}