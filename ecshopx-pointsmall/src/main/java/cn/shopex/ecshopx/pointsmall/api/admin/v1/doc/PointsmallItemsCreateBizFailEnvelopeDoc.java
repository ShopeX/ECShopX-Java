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
 * 仅 OpenAPI 文档；添加商品业务失败信封（HTTP 仍 200）：
 * BadRequest → 控制器局部 @ExceptionHandler（ItemsController:115-129，本端点无 fieldErrors）；
 * Resource → GlobalExceptionHandler DINGO（嵌入缺省 422）。均 {@code {"data":{message,status_code:422}}}。
 * message：核销类型参数不正确 / 商品名称必填 / 请上传商品图片 / 排序值必须为整数 / 商品类型无效 / 运费模板必填 /
 * 请选择品牌 / 请选择商品分类 / 商品组ID格式错误 / 图片数据格式错误 / 图片数据序列化失败 / 请填写规格商品数据 /
 * 规格商品数据格式错误 / 规格图片数据格式错误 / 创建商品失败 / 商品【{名}】非药品・药品数据缺失・药品审核已通过 /
 * 其他服务层异常原文（addItems 统一转 Resource）。
 */
@Schema(
		name = "PointsmallItemsCreateBizFailEnvelope",
		description = "业务失败（HTTP 200，data.status_code=422）")
public class PointsmallItemsCreateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PointsmallItemsCreateBizFailDataDoc data;

	@Schema(name = "PointsmallItemsCreateBizFailData")
	public static class PointsmallItemsCreateBizFailDataDoc {

		@Schema(description =
				"错误文案：核销类型参数不正确 / 商品名称必填 / 请上传商品图片 / 排序值必须为整数 / 商品类型无效 / 运费模板必填 /"
						+ " 请选择品牌 / 请选择商品分类 / 商品组ID格式错误 / 图片数据格式错误 / 请填写规格商品数据 /"
						+ " 规格商品数据格式错误 / 规格图片数据格式错误 / 创建商品失败 / 药品校验文案 / 服务层异常原文",
				example = "商品名称必填")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}