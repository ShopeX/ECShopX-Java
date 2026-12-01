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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；添加商品真实 HTTP 400/401/403/422 失败信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：goods admin ItemsController 类级与方法级均**无 @DingoResponse**（本方法），GlobalExceptionHandler 走默认分支：
 * 真实 401：UnauthorizedException「未登录」；
 * 真实 400（BadRequest）：商品名称必填 / 核销类型参数不正确 / 请上传商品图片 / 排序值必须为整数 / 运费模板必填 / 请选择品牌 /
 * 请选择销售分类 / 审核状态不能为空 / operator_type 不能为空 / 其他产品资料格式不正确 / 其他产品资料最多上传20个文件 / 其他产品资料文件地址不能为空；
 * 真实 403（Forbidden）：未激活 / 未激活或者被禁止登入 / 权限信息有误 / 您没有权限管理此店铺 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加；
 * 真实 422（Resource）：请填写正确的规格数据 / 请选择正确的商品状态 / 非赠品商品销售价必须大于0 / 价格格式错误：{值} / 数值格式错误：{值} /
 * 库存为0-999999999的整数 / 请输入正确的分销佣金 / 发货时间格式错误，请填写非负整数天数（如 2） / 选中的分类不存在 或 错误 / 您选中的主类目不存在 /
 * 您选中的品牌不存在 / 您选中的规格不存在 / 您选中的规格值不存在 / 您选中的参数不存在 / 您选中的参数值不存在 / 您选中的运费模板不存在 /
 * SKU编码重复: {bn} / SKU编码不能重复: {bn} / 该货号商品已存在: {bn} / 无法被设置为赠品 / 请选择商品内容 / 缺少参数数值属性ID /
 * 拼团名称【{名}】的活动价格大于商品价格，请检查后再提交！ / 商品会员价大于销售价，请检查后再提交！；
 * @Activated(goods.items.create) 失败亦走默认分支 → 真实 422 plain。
 */
@Schema(
		name = "GoodsItemsCreatePlainFailEnvelope",
		description = "真实 HTTP 400/401/403/422 标准 ApiResult（无 data；本方法无 Dingo 包装）")
public class GoodsItemsCreatePlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致：400 参数校验 / 401 未登录 / 403 权限/激活 / 422 业务校验与 @Activated 失败", example = "400")
	public Integer code;

	@Schema(description = "错误文案（见类级 javadoc 全量清单：商品名称必填 / 请上传商品图片 / 未激活 / 您没有权限管理此店铺 / 请填写正确的规格数据 等）",
			example = "商品名称必填")
	public String msg;
}